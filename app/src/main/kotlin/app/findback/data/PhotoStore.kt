package app.findback.data

import java.io.File
import java.io.IOException
import java.util.UUID

internal class PhotoStore(private val root: File) {
    fun resolve(path: String): File {
        require(path.matches(Regex("[a-f0-9-]{36}\\.jpg")))
        return File(root, path)
    }

    fun save(source: File): File {
        root.mkdirs()
        val target = resolve("${UUID.randomUUID()}.jpg")
        val temp = File.createTempFile("writing", ".tmp", root)
        try {
            source.inputStream().use { input ->
                temp.outputStream().use { output ->
                    if (input.copyTo(output) == 0L) throw IOException("Empty photo")
                    output.fd.sync()
                }
            }
            if (!temp.renameTo(target)) throw IOException("Cannot finalize photo")
            return target
        } finally {
            temp.delete()
        }
    }

    fun prune(paths: List<String>) {
        if (!root.exists()) return
        val owned = paths.toSet()
        val files = root.listFiles() ?: throw IOException("Cannot inspect photos")
        for (file in files) {
            if (file.name !in owned && !file.delete()) throw IOException("Cannot remove photo")
        }
    }
}
