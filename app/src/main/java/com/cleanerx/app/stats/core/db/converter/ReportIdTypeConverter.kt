package com.cleanerx.app.stats.core.db.converter

import androidx.room.TypeConverter
import com.cleanerx.app.stats.core.ReportId
import java.util.UUID

class ReportIdTypeConverter {
    @TypeConverter
    fun from(value: ReportId): String = value.toString()

    @TypeConverter
    fun to(value: String): ReportId = UUID.fromString(value)
}