package com.cleanerx.app.common.trash.db

import android.content.Context
import androidx.room.Room

/**
 * Simple thread-safe singleton provider for TrashDatabase.
 * Use this if you don't have DI set up for the worker.
 */
object TrashDatabaseSingleton {
    @Volatile
    private var INSTANCE: TrashDatabase? = null

    fun getInstance(context: Context): TrashDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
        }
    }

    private fun buildDatabase(context: Context): TrashDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            TrashDatabase::class.java,
            "trash-db"
        )
            // uncomment if you prefer destructive migrations during development:
            // .fallbackToDestructiveMigration()
            .build()
    }
}
