package com.cleanerx.app.main.storage

import android.os.Build
import android.os.StatFs
import android.os.storage.StorageManager as AndroidStorageManager
import androidx.annotation.RequiresApi
import com.cleanerx.app.R
import com.cleanerx.app.main.ui.dashboard.items.StorageCardVH
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageManager @Inject constructor(
    private val context: android.content.Context
) {

    data class StorageInfo(
        val type: StorageCardVH.StorageType,
        val path: String,
        val totalBytes: Long,
        val freeBytes: Long,
        val usedBytes: Long,
        val percentUsed: Int,
        val isRemovable: Boolean = false,
        val description: String = ""
    ) {
        val percentFree: Int = 100 - percentUsed
        val status: StorageCardVH.StorageStatus = when {
            percentUsed >= 90 -> StorageCardVH.StorageStatus.CRITICAL
            percentUsed >= 75 -> StorageCardVH.StorageStatus.WARNING
            else -> StorageCardVH.StorageStatus.NORMAL
        }

        fun toStorageCardItem(
            lastUpdated: String = getCurrentTime(),
            onClick: () -> Unit = {},
            onLongClick: () -> Unit = {},
            onRefresh: () -> Unit = {},
            onQuickCleanup: () -> Unit = {},
            onViewDetails: () -> Unit = {}
        ): StorageCardVH.Item {
            return StorageCardVH.Item(
                storageType = type,
                total = totalBytes,
                used = usedBytes,
                free = freeBytes,
                percentUsed = percentUsed,
                lastUpdated = lastUpdated,
                onClick = onClick,
                onLongClick = onLongClick,
                onRefresh = onRefresh,
                onQuickCleanup = onQuickCleanup,
                onViewDetails = onViewDetails
            )
        }
    }

    suspend fun getAllStorageInfo(): List<StorageInfo> {
        return withContext(Dispatchers.IO) {
            val storageList = mutableListOf<StorageInfo>()

            // Internal storage
            getInternalStorage()?.let { storageList.add(it) }

            // External storage
            storageList.addAll(getExternalStorages())

            storageList
        }
    }

    private fun getInternalStorage(): StorageInfo? {
        return try {
            val path = File("/storage/emulated/0").absolutePath
            val stat = StatFs(path)
            createStorageInfo(
                type = StorageCardVH.StorageType.INTERNAL,
                path = path,
                stat = stat,
                description = context.getString(R.string.storage_internal)
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getInternalStorageInfo(): StorageCardVH.Item {
        return withContext(Dispatchers.IO) {
            try {
                val stat = StatFs(File("/storage/emulated/0").path)
                val blockSize = stat.blockSizeLong
                val totalBlocks = stat.blockCountLong
                val availableBlocks = stat.availableBlocksLong

                val total = blockSize * totalBlocks
                val free = blockSize * availableBlocks
                val used = total - free
                val percentUsed = if (total > 0) ((used.toDouble() / total) * 100).toInt() else 0

                StorageCardVH.Item(
                    storageType = StorageCardVH.StorageType.INTERNAL,
                    total = total,
                    used = used,
                    free = free,
                    percentUsed = percentUsed,
                    lastUpdated = getCurrentTime(),
                    onClick = {
                        // Navigate to detailed storage analyzer
                        // DashboardFragmentDirections.actionDashboardFragmentToDeviceStorageFragment().navigate()
                    },
                    onRefresh = {
                        // Refresh logic
                    }
                )
            } catch (e: Exception) {
                // Return default item on error
                StorageCardVH.Item(
                    storageType = StorageCardVH.StorageType.INTERNAL,
                    total = 0,
                    used = 0,
                    free = 0,
                    percentUsed = 0,
                    lastUpdated = getCurrentTime()
                )
            }
        }
    }

    private fun getExternalStorages(): List<StorageInfo> {
        val storages = mutableListOf<StorageInfo>()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val storageManager = context.getSystemService(AndroidStorageManager::class.java)
                storageManager.storageVolumes.forEach { volume ->
                    if (volume.isRemovable) {
                        try {
                            val directory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                volume.directory
                            } else {
                                // For API < 30, try to get path from volume
                                val volumePath = getVolumePath(volume)
                                volumePath?.let { File(it) }
                            }

                            directory?.let { dir ->
                                if (dir.exists()) {
                                    val stat = StatFs(dir.absolutePath)
                                    storages.add(
                                        createStorageInfo(
                                            type = StorageCardVH.StorageType.EXTERNAL,
                                            path = dir.absolutePath,
                                            stat = stat,
                                            isRemovable = true,
                                            description = context.getString(R.string.storage_external)
                                        )
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            // Skip this volume
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Fallback for older APIs
            val externalPath = getExternalStoragePath()
            if (externalPath != null) {
                val stat = StatFs(externalPath)
                storages.add(
                    createStorageInfo(
                        type = StorageCardVH.StorageType.EXTERNAL,
                        path = externalPath,
                        stat = stat,
                        isRemovable = true,
                        description = context.getString(R.string.storage_external)
                    )
                )
            }
        }

        return storages
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun getVolumePath(volume: android.os.storage.StorageVolume): String? {
        return try {
            // Try to get path using reflection for older APIs
            val getPathMethod = volume.javaClass.getMethod("getPath")
            getPathMethod.invoke(volume) as? String
        } catch (e: Exception) {
            null
        }
    }

    private fun createStorageInfo(
        type: StorageCardVH.StorageType,
        path: String,
        stat: StatFs,
        isRemovable: Boolean = false,
        description: String
    ): StorageInfo {
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong

        val totalBytes = blockSize * totalBlocks
        val freeBytes = blockSize * availableBlocks
        val usedBytes = totalBytes - freeBytes
        val percentUsed = if (totalBytes > 0) {
            ((usedBytes.toDouble() / totalBytes) * 100).toInt()
        } else {
            0
        }

        return StorageInfo(
            type = type,
            path = path,
            totalBytes = totalBytes,
            freeBytes = freeBytes,
            usedBytes = usedBytes,
            percentUsed = percentUsed,
            isRemovable = isRemovable,
            description = description
        )
    }

    private fun getExternalStoragePath(): String? {
        return try {
            // Try standard external storage paths
            val externalStorage = System.getenv("EXTERNAL_STORAGE")
            externalStorage ?: "/storage/sdcard"
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        fun getCurrentTime(): String {
            return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        }
    }
}