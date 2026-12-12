package app.findback.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import app.findback.domain.Evidence
import app.findback.domain.Source
import java.io.File
import java.io.IOException

internal enum class Transform { IMPORT, ROTATE, CROP }

internal class Images(private val context: Context) {
    private val drafts = File(context.cacheDir, "drafts")

    fun clear() {
        drafts.listFiles()?.forEach { it.delete() }
    }

    fun temporary(): File {
        drafts.mkdirs()
        return File.createTempFile("capture", ".jpg", drafts)
    }

    fun pick(uri: Uri): Evidence {
        val temp = temporary()
        try {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException()
            stream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            return prepare(Evidence(temp, Source.PHOTO_PICKER))
        } finally {
            temp.delete()
        }
    }

    fun prepare(input: Evidence, transform: Transform = Transform.IMPORT): Evidence {
        val image = decode(input.file, 2048) ?: throw IOException("Unreadable photo")
        val matrix = Matrix()
        val exif = ExifInterface(input.file)
        if (exif.isFlipped) matrix.postScale(-1f, 1f)
        matrix.postRotate(if (transform == Transform.ROTATE) 90f else exif.rotationDegrees.toFloat())
        val side = minOf(image.width, image.height)
        val x = if (transform == Transform.CROP) (image.width - side) / 2 else 0
        val y = if (transform == Transform.CROP) (image.height - side) / 2 else 0
        val result = Bitmap.createBitmap(
            image, x, y,
            if (transform == Transform.CROP) side else image.width,
            if (transform == Transform.CROP) side else image.height,
            matrix, true,
        )
        val file = temporary()
        file.outputStream().use {
            if (!result.compress(Bitmap.CompressFormat.JPEG, 90, it)) throw IOException()
        }
        return Evidence(file, input.source)
    }

    companion object {
        fun decode(file: File, maxEdge: Int): Bitmap? {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, options)
            val longest = maxOf(options.outWidth, options.outHeight)
            if (longest <= 0) return null
            options.inJustDecodeBounds = false
            options.inSampleSize = 1
            while (longest / options.inSampleSize > maxEdge) options.inSampleSize *= 2
            return BitmapFactory.decodeFile(file.path, options)
        }
    }
}
