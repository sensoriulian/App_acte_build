package ro.sensoriulian.expirari.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import ro.sensoriulian.expirari.alerts.AlertScheduler

/** Export / import manual în fișier .json, fără cloud. */
object BackupManager {

    fun toJson(docs: List<DocumentEntity>): String {
        val arr = JSONArray()
        docs.forEach { d ->
            arr.put(JSONObject().apply {
                put("title", d.title)
                put("subtitle", d.subtitle)
                put("category", d.category.name)
                put("templateKey", d.templateKey)
                put("issueDateMillis", d.issueDateMillis ?: JSONObject.NULL)
                put("expiryDateMillis", d.expiryDateMillis)
                put("leadWeeksBefore", d.leadWeeksBefore)
                put("repeatIntervalDays", d.repeatIntervalDays)
                put("notifyHour", d.notifyHour)
                put("notifyMinute", d.notifyMinute)
                put("isArchived", d.isArchived)
                put("renewedAtMillis", d.renewedAtMillis ?: JSONObject.NULL)
                put("notes", d.notes)
                put("createdAtMillis", d.createdAtMillis)
            })
        }
        return JSONObject()
            .put("app", "expirari")
            .put("format", 1)
            .put("exportedAt", System.currentTimeMillis())
            .put("documents", arr)
            .toString(2)
    }

    fun fromJson(text: String): List<DocumentEntity> {
        val root = JSONObject(text)
        val arr = root.getJSONArray("documents")
        val now = System.currentTimeMillis()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DocumentEntity(
                title = o.getString("title"),
                subtitle = o.optString("subtitle", ""),
                category = runCatching { DocumentCategory.valueOf(o.optString("category")) }
                    .getOrDefault(DocumentCategory.ALTELE),
                templateKey = o.optString("templateKey", ""),
                issueDateMillis = if (o.isNull("issueDateMillis")) null else o.optLong("issueDateMillis"),
                expiryDateMillis = o.getLong("expiryDateMillis"),
                leadWeeksBefore = o.optInt("leadWeeksBefore", 6),
                repeatIntervalDays = o.optInt("repeatIntervalDays", 14),
                notifyHour = o.optInt("notifyHour", 9),
                notifyMinute = o.optInt("notifyMinute", 0),
                isArchived = o.optBoolean("isArchived", false),
                renewedAtMillis = if (o.isNull("renewedAtMillis")) null else o.optLong("renewedAtMillis"),
                lastNotifiedMillis = now,
                notes = o.optString("notes", ""),
                createdAtMillis = o.optLong("createdAtMillis", now)
            )
        }
    }

    suspend fun export(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val docs = AppDatabase.get(context).documentDao().getAll()
        val out = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw IllegalStateException("Cannot open file")
        out.use { it.write(toJson(docs).toByteArray(Charsets.UTF_8)) }
        docs.size
    }

    suspend fun import(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open file")
        val text = input.use { it.readBytes().toString(Charsets.UTF_8) }
        val docs = fromJson(text)
        val db = AppDatabase.get(context)
        val dao = db.documentDao()
        dao.getAll().forEach { AlertScheduler.cancel(context, it.id) }
        db.withTransaction {
            dao.deleteAll()
            dao.insertAll(docs)
        }
        AlertScheduler.rescheduleAll(context)
        docs.size
    }
}
