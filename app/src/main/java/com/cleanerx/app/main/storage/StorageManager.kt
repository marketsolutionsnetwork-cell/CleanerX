package com.cleanerx.app.main.storage

import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class StorageManager @Inject constructor() {

    suspend fun getStorageInfo(): StorageInfo {
        return withContext(Dispatchers.IO) {
            try {
                val path = File("/storage/emulated/0").absolutePath
                val stat = StatFs(path)

                val blockSize = stat.blockSizeLong
                val totalBlocks = stat.blockCountLong
                val availableBlocks = stat.availableBlocksLong

                val total = blockSize * totalBlocks
                val free = blockSize * availableBlocks
                val used = total - free
                val percentUsed = if (total > 0) ((used.toDouble() / total) * 100).toInt() else 0

                StorageInfo(
                    total = total,
                    used = used,
                    free = free,
                    percentUsed = percentUsed
                )
            } catch (e: Exception) {
                // Fallback
                StorageInfo(
                    total = 0,
                    used = 0,
                    free = 0,
                    percentUsed = 0
                )
            }
        }
    }

    data class StorageInfo(
        val total: Long,
        val used: Long,
        val free: Long,
        val percentUsed: Int
    ) {
        fun formatSize(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
            return String.format("%.1f %s",
                bytes / 1024.0.pow(digitGroups.toDouble()),
                units[digitGroups]
            )
        }

        val totalFormatted: String get() = formatSize(total)
        val usedFormatted: String get() = formatSize(used)
        val freeFormatted: String get() = formatSize(free)
    }
}