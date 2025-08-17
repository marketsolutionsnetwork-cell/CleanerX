package com.cleanerx.app.common.trash.models

import android.content.Context
import com.cleanerx.app.common.trash.Prefs
import com.cleanerx.app.common.trash.TrashManagerImpl
import com.cleanerx.app.common.trash.db.TrashDatabaseSingleton
import kotlinx.coroutines.runBlocking
import java.io.File

object TrashHelper {
    /**
     * Try to move to trash if enabled, otherwise permanently delete.
     * Returns true if the file was handled (moved or deleted).
     */
    fun deleteFileOrTrash(context: Context, path: String, source: String? = null): Boolean {
        return if (Prefs.isRecycleBinEnabled(context)) {
            // moveToTrash is suspending; call it in a blocking manner if caller is not coroutine-friendly.
            try {
                val db = TrashDatabaseSingleton.getInstance(context)
                val manager = TrashManagerImpl(context, db)
                runBlocking {
                    manager.moveToTrash(path, source)
                }
                // show snackbar with action to open Trash (if you have Activity context)
                // NOTE: don't show UI from a background worker; instead show from the Activity that initiated deletion.
                true
            } catch (t: Throwable) {
                // fallback: try immediate deletion to avoid leaving user files undeleted
                val f = File(path)
                f.deleteRecursively()
            }
        } else {
            val f = File(path)
            f.deleteRecursively()
        }
    }
}
