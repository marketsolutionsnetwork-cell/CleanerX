package com.cleanerx.app.stats.core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cleanerx.app.common.room.APathTypeConverter
import com.cleanerx.app.common.room.InstantConverter
import com.cleanerx.app.common.room.PkgIdTypeConverter
import com.cleanerx.app.common.room.SDMToolTypeConverter
import com.cleanerx.app.stats.core.db.converter.AffectedFileActionConverter
import com.cleanerx.app.stats.core.db.converter.ReportIdTypeConverter
import com.cleanerx.app.stats.core.db.converter.ReportStatusConverter

@Database(
    entities = [
        ReportEntity::class,
        AffectedPathEntity::class,
        AffectedPkgEntity::class,
    ],
    version = 1,
    autoMigrations = [
        //AutoMigration(1, 2)
    ],
    exportSchema = true,
)
@TypeConverters(
    InstantConverter::class,
    ReportIdTypeConverter::class,
    SDMToolTypeConverter::class,
    ReportStatusConverter::class,
    AffectedFileActionConverter::class,
    APathTypeConverter::class,
    PkgIdTypeConverter::class,
)
abstract class ReportsRoomDb : RoomDatabase() {
    abstract fun reports(): ReportsDao
    abstract fun paths(): AffectedPathsDao
    abstract fun pkgs(): AffectedPkgsDao
}