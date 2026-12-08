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
    val query = MutableStateFlow("")

    /** Id-ul documentului pentru care s-a apăsat "Reînnoit" din notificare. */
    val renewRequest = MutableStateFlow<Long?>(null)

    val visible: StateFlow<List<DocumentEntity>> = combine(active, filter, query) { list, f, q ->
        list.filter { d ->
            (f == null || d.category == f) &&
                (q.isBlank() || d.title.contains(q, true) || d.subtitle.contains(q, true) || d.notes.contains(q, true))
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
                dao.update(toSave)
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
            onDone()
        }
    }

    /** Arhivează documentul vechi în Istoric și creează unul nou cu noua dată; reprogramează alertele. */
    fun renew(doc: DocumentEntity, newExpiry: LocalDate) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            AlertScheduler.cancel(ctx, doc.id)
            NotificationHelper.cancel(ctx, doc.id)
            dao.update(doc.copy(isArchived = true, renewedAtMillis = now))
            val fresh = doc.copy(
                id = 0,
                isArchived = false,
                renewedAtMillis = null,
                issueDateMillis = Dates.toMillis(Dates.today()),
                expiryDateMillis = Dates.toMillis(newExpiry),
                lastNotifiedMillis = now,
                createdAtMillis = now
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

    fun importFrom(uri: Uri, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { BackupManager.import(ctx, uri) })
        }
    }
}
