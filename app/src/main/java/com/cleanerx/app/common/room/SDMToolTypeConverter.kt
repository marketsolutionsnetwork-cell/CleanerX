package com.cleanerx.app.common.room

import androidx.room.TypeConverter
import com.cleanerx.app.main.core.SDMTool

class SDMToolTypeConverter {
    @TypeConverter
    fun from(value: SDMTool.Type): String = value.toString()

    @TypeConverter
    fun to(value: String): SDMTool.Type = SDMTool.Type.valueOf(value)
}