package com.cleanerx.app.common.trash.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cleanerx.app.common.trash.TrashManagerImpl
import com.cleanerx.app.common.trash.db.TrashDatabaseSingleton

// If using Hilt: annotate with @HiltWorker and use AssistedInject
class TrashCleanupWorker(
    context: Context,
    params: WorkerParameters,
    // If you can't inject TrashManager via Hilt, obtain DB & manager inside doWork
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val entryId = inputData.getString("entryId")
            // Lazy obtain DB + TrashManager
            val db = TrashDatabaseSingleton.getInstance(applicationContext) // or inject
            val manager = TrashManagerImpl(applicationContext, db)
            if (entryId != null) {
                val ok = manager.deletePermanently(entryId)
                if (ok) Result.success() else Result.retry()
            } else {
                manager.cleanupExpired()
                Result.success()
            }
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}
