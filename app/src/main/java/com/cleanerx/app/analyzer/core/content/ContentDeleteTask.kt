package com.cleanerx.app.analyzer.core.content

import com.cleanerx.app.analyzer.core.AnalyzerTask
import com.cleanerx.app.common.ByteFormatter
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.storage.StorageId
import com.cleanerx.app.stats.core.ReportDetails
import com.cleanerx.app.stats.core.Reportable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ContentDeleteTask(
    val storageId: StorageId,
    val groupId: ContentGroup.Id,
    val targetPkg: InstallId? = null,
    val targets: Set<APath>,
) : AnalyzerTask, Reportable {

    @Parcelize
    data class Result(
        override val affectedSpace: Long,
        override val affectedPaths: Set<APath>,
    ) : AnalyzerTask.Result, ReportDetails.AffectedSpace, ReportDetails.AffectedPaths {

        override val primaryInfo: CaString
            get() = caString {
                val itemText = getQuantityString2(
                    com.cleanerx.app.common.R.plurals.general_delete_success_deleted_x,
                    affectedPaths.size,
                )
                val spaceText = run {
                    val (spaceFormatted, spaceQuantity) = ByteFormatter.formatSize(this, affectedSpace)
                    getQuantityString2(
                        com.cleanerx.app.common.R.plurals.general_result_x_space_freed,
                        spaceQuantity,
                        spaceFormatted,
                    )
                }
                "$itemText $spaceText"
            }
    }
}