package com.studypilot.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

object AttachmentStore {
    const val MAX_BYTES = 25L * 1024 * 1024

    class Copied(val name: String, val mime: String, val storedName: String, val size: Long)

    private fun dir(context: Context): File = File(context.filesDir, "attachments").also { it.mkdirs() }

    fun fileFor(context: Context, storedName: String): File = File(dir(context), storedName)

    fun deleteFile(context: Context, storedName: String) {
        fileFor(context, storedName).delete()
    }

    fun copyIn(context: Context, uri: Uri): Copied {
        val resolver = context.contentResolver
        var name = "file"
        var declared = -1L
        resolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val nameCol = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameCol >= 0 && !c.isNull(nameCol)) name = c.getString(nameCol)
                val sizeCol = c.getColumnIndex(OpenableColumns.SIZE)
                if (sizeCol >= 0 && !c.isNull(sizeCol)) declared = c.getLong(sizeCol)
            }
        }
        if (declared > MAX_BYTES) throw IllegalArgumentException("That file is bigger than 25 MB.")
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60)
        val storedName = "${System.currentTimeMillis()}_$safe"
        val target = fileFor(context, storedName)
        try {
            val input = resolver.openInputStream(uri) ?: throw IllegalStateException("Could not open that file.")
            input.use { source ->
                target.outputStream().use { out ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_BYTES) throw IllegalArgumentException("That file is bigger than 25 MB.")
                        out.write(buffer, 0, read)
                    }
                }
            }
            return Copied(name, mime, storedName, target.length())
        } catch (e: Exception) {
            target.delete()
            throw e
        }
    }
}
