package ro.sensoriulian.expirari.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ro.sensoriulian.expirari.alerts.AlertScheduler
import ro.sensoriulian.expirari.alerts.NotificationHelper
import ro.sensoriulian.expirari.data.AppDatabase
import ro.sensoriulian.expirari.data.BackupManager
import ro.sensoriulian.expirari.data.CalendarExport
import ro.sensoriulian.expirari.data.PhotoStore
import ro.sensoriulian.expirari.data.DocumentCategory
import ro.sensoriulian.expirari.data.DocumentEntity
import ro.sensoriulian.expirari.util.Dates
import java.time.LocalDate

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).documentDao()
    private val ctx get() = getApplication<Application>()

    val active: StateFlow<List<DocumentEntity>> =
        dao.observeActive().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archived: StateFlow<List<DocumentEntity>> =
        dao.observeArchived().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filter = MutableStateFlow<DocumentCategory?>(null)
    val ownerFilter = MutableStateFlow<String?>(null)
    val query = MutableStateFlow("")

    /** Deschide tab-ul Setări (din notificarea de backup). */
    val openSettings = MutableStateFlow(false)

    /** Persoane / vehicule distincte, pentru filtre și sugestii. */
    val owners: StateFlow<List<String>> = combine(active, archived) { a, b ->
        (a + b).map { it.owner.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Id-ul documentului pentru care s-a apăsat "Reînnoit" din notificare. */
    val renewRequest = MutableStateFlow<Long?>(null)

    val visible: StateFlow<List<DocumentEntity>> = combine(active, filter, ownerFilter, query) { list, f, o, q ->
        list.filter { d ->
            (f == null || d.category == f) &&
                (o == null || d.owner.trim().equals(o, true)) &&
                (q.isBlank() || d.title.contains(q, true) || d.subtitle.contains(q, true) ||
                    d.notes.contains(q, true) || d.owner.contains(q, true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun get(id: Long): DocumentEntity? = dao.getById(id)

    fun save(doc: DocumentEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val toSave = doc.copy(lastNotifiedMillis = now)
            val saved = if (toSave.id == 0L) {
                val id = dao.insert(toSave)
                toSave.copy(id = id)
            } else {
                val old = dao.getById(toSave.id)
                dao.update(toSave)
                if (old != null) {
                    if (old.photoFront != toSave.photoFront) PhotoStore.delete(ctx, old.photoFront)
                    if (old.photoBack != toSave.photoBack) PhotoStore.delete(ctx, old.photoBack)
                }
                toSave
            }
            AlertScheduler.schedule(ctx, saved)
            onDone()
        }
    }

    fun delete(doc: DocumentEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            AlertScheduler.cancel(ctx, doc.id)
            NotificationHelper.cancel(ctx, doc.id)
            dao.delete(doc)
            PhotoStore.delete(ctx, doc.photoFront)
            PhotoStore.delete(ctx, doc.photoBack)
            onDone()
        }
    }

    /** Arhivează documentul vechi în Istoric și creează unul nou cu noua dată; reprogramează alertele. */
    fun renew(doc: DocumentEntity, newExpiry: LocalDate, cost: Double?) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            AlertScheduler.cancel(ctx, doc.id)
            NotificationHelper.cancel(ctx, doc.id)
            // Pozele trec la noul termen; înregistrarea din Istoric își păstrează costul.
            dao.update(doc.copy(isArchived = true, renewedAtMillis = now, photoFront = null, photoBack = null))
            val fresh = doc.copy(
                id = 0,
                isArchived = false,
                renewedAtMillis = null,
                issueDateMillis = Dates.toMillis(Dates.today()),
                expiryDateMillis = Dates.toMillis(newExpiry),
                lastNotifiedMillis = now,
                createdAtMillis = now,
                cost = cost
            )
            val id = dao.insert(fresh)
            AlertScheduler.schedule(ctx, fresh.copy(id = id))
        }
    }

    fun exportTo(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { BackupManager.export(ctx, uri) })
        }
    }

    fun exportCalendar(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { CalendarExport.export(ctx, uri) })
        }
    }

    fun backupNow(onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { BackupManager.autoBackup(ctx) })
        }
    }

    fun importFrom(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { BackupManager.import(ctx, uri) })
        }
    }
}
