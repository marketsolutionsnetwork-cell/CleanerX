package com.cleanerx.app.stats.core.db.converter

import androidx.room.TypeConverter
import com.cleanerx.app.stats.core.AffectedPath

class AffectedFileActionConverter {
    @TypeConverter
    fun from(value: AffectedPath.Action): String = value.toString()

    @TypeConverter
    fun to(value: String): AffectedPath.Action = AffectedPath.Action.valueOf(value)
}