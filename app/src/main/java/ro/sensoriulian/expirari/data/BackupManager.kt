package ro.sensoriulian.expirari.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import ro.sensoriulian.expirari.alerts.AlertScheduler
import java.io.ByteArrayInputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Backup fără cloud: un fișier .zip cu expirari.json + pozele documentelor.
 * Importul acceptă și fișierele .json vechi (fără poze).
 */
object BackupManager {
    const val AUTO_FILE_NAME = "expirari_backup_auto.zip"
    private const val JSON_ENTRY = "expirari.json"
    private const val PHOTO_PREFIX = "photos/"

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
                put("owner", d.owner)
                put("cost", d.cost ?: JSONObject.NULL)
                put("photoFront", d.photoFront ?: JSONObject.NULL)
                put("photoBack", d.photoBack ?: JSONObject.NULL)
            })
        }
        return JSONObject()
            .put("app", "expirari")
            .put("format", 2)
            .put("exportedAt", System.currentTimeMillis())
            .put("documents", arr)
            .toString(2)
    }

    fun fromJson(text: String): List<DocumentEntity> {
        val root = JSONObject(text)
        val arr = root.getJSONArray("documents")
        val now = System.currentTimeMillis()
        fun JSONObject.optStringOrNull(k: String): String? = if (isNull(k) || !has(k)) null else optString(k)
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
                createdAtMillis = o.optLong("createdAtMillis", now),
                owner = o.optString("owner", ""),
                cost = if (!o.has("cost") || o.isNull("cost")) null else o.optDouble("cost"),
                photoFront = o.optStringOrNull("photoFront"),
                photoBack = o.optStringOrNull("photoBack")
            )
        }
    }

    private suspend fun writeZip(context: Context, out: OutputStream): Int {
        val docs = AppDatabase.get(context).documentDao().getAll()
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(toJson(docs).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            docs.flatMap { listOfNotNull(it.photoFront, it.photoBack) }.distinct().forEach { name ->
                val f = PhotoStore.file(context, name)
                if (f.exists()) {
                    zip.putNextEntry(ZipEntry(PHOTO_PREFIX + name))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        return docs.size
    }

    suspend fun export(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val out = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw IllegalStateException("Cannot open file")
        val n = writeZip(context, out)
        Prefs.setLastBackup(context, System.currentTimeMillis())
        n
    }

    /** Backup automat în folderul ales (suprascrie mereu același fișier). */
    suspend fun autoBackup(context: Context): Int = withContext(Dispatchers.IO) {
        val tree = Prefs.autoBackupUri(context) ?: throw IllegalStateException("No folder")
        val dir = DocumentFile.fromTreeUri(context, Uri.parse(tree))
            ?: throw IllegalStateException("Folder unavailable")
        val target = dir.findFile(AUTO_FILE_NAME)
            ?: dir.createFile("application/zip", AUTO_FILE_NAME)
            ?: throw IllegalStateException("Cannot create file")
        val out = context.contentResolver.openOutputStream(target.uri, "wt")
            ?: throw IllegalStateException("Cannot open file")
        val n = writeZip(context, out)
        Prefs.setLastBackup(context, System.currentTimeMillis())
        n
    }

    fun folderName(context: Context): String? {
        val tree = Prefs.autoBackupUri(context) ?: return null
        return runCatching { DocumentFile.fromTreeUri(context, Uri.parse(tree))?.name }.getOrNull()
    }

    suspend fun import(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot open file")
        val isZip = bytes.size > 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
        val jsonText: String = if (isZip) {
            var json: String? = null
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    when {
                        name == JSON_ENTRY -> json = zip.readBytes().toString(Charsets.UTF_8)
                        name.startsWith(PHOTO_PREFIX) && !entry.isDirectory -> {
                            val fileName = File(name).name
                            if (fileName.isNotBlank() && !fileName.contains("..")) {
                                PhotoStore.file(context, fileName).outputStream().use { zip.copyTo(it) }
                            }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            json ?: throw IllegalStateException("expirari.json missing")
        } else {
            bytes.toString(Charsets.UTF_8)
        }
        val docs = fromJson(jsonText)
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
