package ro.sensoriulian.expirari.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** Pozele documentelor: stocate doar intern (filesDir/photos), fără galerie sau cloud. */
object PhotoStore {
    private const val MAX_SIDE = 1600

    fun dir(c: Context): File = File(c.filesDir, "photos").apply { mkdirs() }

    fun file(c: Context, name: String): File = File(dir(c), name)

    /** URI temporar pentru camera de sistem (TakePicture). */
    fun newCaptureUri(c: Context): Uri {
        val folder = File(c.cacheDir, "captures").apply { mkdirs() }
        folder.listFiles()?.forEach { it.delete() }
        val f = File(folder, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(c, c.packageName + ".fileprovider", f)
    }

    /** Copiază o imagine (cameră/galerie) micșorată și rotită corect; întoarce numele fișierului. */
    suspend fun importFrom(c: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val cr = c.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= MAX_SIDE || bounds.outHeight / (sample * 2) >= MAX_SIDE) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            var bmp = cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return@runCatching null

            val rotation = cr.openInputStream(uri)?.use {
                when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
            val scale = MAX_SIDE.toFloat() / maxOf(bmp.width, bmp.height)
            if (rotation != 0f || scale < 1f) {
                val m = Matrix()
                if (scale < 1f) m.postScale(scale, scale)
                if (rotation != 0f) m.postRotate(rotation)
                bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            }
            val name = "doc_${UUID.randomUUID()}.jpg"
            file(c, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            name
        }.getOrNull()
    }

    suspend fun load(c: Context, name: String, maxSide: Int): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val f = file(c, name)
            if (!f.exists()) return@runCatching null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(f.path, bounds)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
            BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })
        }.getOrNull()
    }

    fun delete(c: Context, name: String?) {
        if (name.isNullOrBlank()) return
        runCatching { file(c, name).delete() }
    }

    /** Șterge pozele care nu mai aparțin niciunui document (mai vechi de o zi). */
    suspend fun cleanup(c: Context) = withContext(Dispatchers.IO) {
        val used = AppDatabase.get(c).documentDao().getAll()
            .flatMap { listOfNotNull(it.photoFront, it.photoBack) }
            .toSet()
        val dayAgo = System.currentTimeMillis() - 24L * 3600 * 1000
        dir(c).listFiles()?.forEach { f ->
            if (f.name !in used && f.lastModified() < dayAgo) f.delete()
        }
    }
}
