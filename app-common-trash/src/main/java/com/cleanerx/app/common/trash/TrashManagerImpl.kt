package com.cleanerx.app.common.trash

import android.content.Context
import androidx.work.*
import com.cleanerx.app.common.trash.db.TrashDatabase
import com.cleanerx.app.common.trash.models.TrashEntry
import com.cleanerx.app.common.trash.models.TrashManager
import com.cleanerx.app.common.trash.service.TrashCleanupWorker
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.math.max

class TrashManagerImpl(
    private val context: Context,
    private val db: TrashDatabase,
    private val trashRootDir: File = File(context.getExternalFilesDir(null), "sdmaid_trash"),
    private val workManager: WorkManager = WorkManager.getInstance(context)
) : TrashManager {

    init {
        if (!trashRootDir.exists()) trashRootDir.mkdirs()
    }

    override suspend fun moveToTrash(filePath: String, source: String?): TrashEntry {
        val f = File(filePath)
        val now = System.currentTimeMillis()
        val expire = now + 24L * 60 * 60 * 1000 // 24 hours

        val dest = File(trashRootDir, "${now}_${f.name}")

        val moved = tryMoveOrCopy(f, dest)

        val entry = TrashEntry(
            originalPath = filePath,
            trashPath = dest.absolutePath,
            size = if (dest.exists()) dest.length() else 0L,
            mimeType = null,
            deletedAtMillis = now,
            expireAtMillis = expire,
            source = source
        )
        db.trashDao().insert(entry)
        scheduleDeletion(entry)
        return entry
    }

    private fun tryMoveOrCopy(src: File, dst: File): Boolean {
        // try rename
        try {
            if (src.renameTo(dst)) return true
        } catch (_: Throwable) {}
        // try NIO
        try {
            Files.move(src.toPath(), dst.toPath())
            return true
        } catch (_: Throwable) {}
        // fallback: copy streams
        try {
            FileInputStream(src).use { input ->
                FileOutputStream(dst).use { out ->
                    input.copyTo(out)
                }
            }
            if (!src.delete()) {
                dst.delete()
                return false
            }
            return true
        } catch (_: Throwable) {
            // last resort: fail
            return false
        }
    }

    override suspend fun restore(entryId: String): Boolean {
        val entry = db.trashDao().get(entryId) ?: return false
        val src = File(entry.trashPath)
        val dest = File(entry.originalPath)
        dest.parentFile?.mkdirs()
        val ok = tryMoveOrCopy(src, dest)
        if (ok) {
            db.trashDao().delete(entry)
        }
        return ok
    }

    override suspend fun deletePermanently(entryId: String): Boolean {
        val entry = db.trashDao().get(entryId) ?: return false
        val f = File(entry.trashPath)
        val ok = if (f.exists()) f.deleteRecursively() else true
        if (ok) db.trashDao().delete(entry)
        return ok
    }

    override suspend fun cleanupExpired() {
        val now = System.currentTimeMillis()
        val expired = db.trashDao().getExpired(now)
        expired.forEach { e ->
            try {
                val f = File(e.trashPath)
                if (f.exists()) f.deleteRecursively()
            } catch (_: Throwable) {}
            db.trashDao().delete(e)
        }
    }

    private fun scheduleDeletion(entry: TrashEntry) {
        val delay = max(0L, entry.expireAtMillis - System.currentTimeMillis())
        val data = Data.Builder().putString("entryId", entry.id).build()
        val req = OneTimeWorkRequestBuilder<TrashCleanupWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
        workManager.enqueue(req)
    }
}
