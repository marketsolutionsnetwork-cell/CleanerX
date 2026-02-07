package com.cleanerx.app.common.trash.models

interface TrashManager {
    suspend fun moveToTrash(filePath: String, source: String? = null): TrashEntry
    suspend fun restore(entryId: String): Boolean
    suspend fun deletePermanently(entryId: String): Boolean
    suspend fun cleanupExpired()
}