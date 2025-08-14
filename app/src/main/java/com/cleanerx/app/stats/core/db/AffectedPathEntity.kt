package com.cleanerx.app.stats.core.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.stats.core.AffectedPath
import com.cleanerx.app.stats.core.ReportId

@Entity(tableName = "affected_paths")
data class AffectedPathEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "report_id") override val reportId: ReportId,
    @ColumnInfo(name = "action") override val action: AffectedPath.Action,
    @ColumnInfo(name = "path") override val path: APath,
) : AffectedPath {
    companion object {
        fun from(report: AffectedPath) = AffectedPathEntity(
            reportId = report.reportId,
            action = report.action,
            path = report.path,
        )
    }
}