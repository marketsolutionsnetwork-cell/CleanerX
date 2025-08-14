package com.cleanerx.app.common.room

import androidx.room.TypeConverter
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.toPkgId

class PkgIdTypeConverter {
    @TypeConverter
    fun from(value: Pkg.Id): String = value.name

    @TypeConverter
    fun to(value: String): Pkg.Id = value.toPkgId()
}