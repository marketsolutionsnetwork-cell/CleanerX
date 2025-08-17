package com.cleanerx.app.common.trash.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "trash")
data class TrashEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val originalPath: String,
    val trashPath: String,
    val size: Long,
    val mimeType: String?,
    val deletedAtMillis: Long,
    val expireAtMillis: Long,
    val source: String? // usedBy
)