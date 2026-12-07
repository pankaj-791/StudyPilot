package com.studypilot.app.guard

import android.content.Context
import com.studypilot.app.domain.BlockEvent
import com.studypilot.app.domain.BlockLogic
import java.io.File

object BlockLog {
    private const val FILE = "block_log.txt"
    private const val MAX_BYTES = 200_000L
    private const val KEEP = 3000
    private val lock = Any()

    fun append(context: Context, packageName: String, nowMs: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            try {
                val file = File(context.filesDir, FILE)
                file.appendText(BlockLogic.format(BlockEvent(nowMs, packageName)) + "\n")
                if (file.length() > MAX_BYTES) {
                    val kept = BlockLogic.trim(readFile(file), KEEP)
                    file.writeText(kept.joinToString("\n") { BlockLogic.format(it) } + "\n")
                }
            } catch (e: Exception) {
                // Logging must never break blocking.
            }
        }
    }

    fun readAll(context: Context): List<BlockEvent> = synchronized(lock) {
        try {
            readFile(File(context.filesDir, FILE))
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun clear(context: Context) {
        synchronized(lock) {
            try {
                File(context.filesDir, FILE).delete()
            } catch (e: Exception) {
                // Nothing to do if the file cannot be removed.
            }
        }
    }

    private fun readFile(file: File): List<BlockEvent> =
        if (!file.exists()) emptyList() else file.readLines().mapNotNull { BlockLogic.parse(it) }
}
