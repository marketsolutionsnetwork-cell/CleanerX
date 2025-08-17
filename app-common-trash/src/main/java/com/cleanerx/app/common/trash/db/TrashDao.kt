package com.cleanerx.app.common.trash.db

import kotlinx.coroutines.flow.Flow
import androidx.room.*
import com.cleanerx.app.common.trash.models.TrashEntry

@Dao
interface TrashDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TrashEntry)

    @Query("SELECT * FROM trash ORDER BY deletedAtMillis DESC")
    suspend fun getAll(): List<TrashEntry>

    @Query("SELECT * FROM trash ORDER BY deletedAtMillis DESC")
    fun getAllFlow(): Flow<List<TrashEntry>>

    @Query("SELECT * FROM trash WHERE id = :id")
    suspend fun get(id: String): TrashEntry?

    @Delete
    suspend fun delete(entry: TrashEntry)

    @Query("DELETE FROM trash WHERE expireAtMillis <= :now")
    suspend fun deleteExpired(now: Long)

    @Query("SELECT * FROM trash WHERE expireAtMillis <= :now")
    suspend fun getExpired(now: Long): List<TrashEntry>
}
