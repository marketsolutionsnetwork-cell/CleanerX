package com.cleanerx.app.common.trash.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cleanerx.app.common.trash.models.TrashEntry

@Database(entities = [TrashEntry::class], version = 1, exportSchema = false)
abstract class TrashDatabase : RoomDatabase() {
    abstract fun trashDao(): TrashDao
}
