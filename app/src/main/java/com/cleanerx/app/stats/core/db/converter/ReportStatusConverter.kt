package com.cleanerx.app.stats.core.db.converter

import androidx.room.TypeConverter
import com.cleanerx.app.stats.core.Report

class ReportStatusConverter {
    @TypeConverter
    fun from(value: Report.Status): String = value.toString()

    @TypeConverter
    fun to(value: String): Report.Status = Report.Status.valueOf(value)
}