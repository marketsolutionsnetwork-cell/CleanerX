package com.cleanerx.app.appcleaner.core.tasks

import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.common.ByteFormatter
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.serialization.KClassParcelizer
import com.cleanerx.app.stats.core.ReportDetails
import com.cleanerx.app.stats.core.Reportable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.TypeParceler
import kotlin.reflect.KClass

@Parcelize
@TypeParceler<KClass<out ExpendablesFilter>, KClassParcelizer>()
data class AppCleanerProcessingTask(
    val targetPkgs: Set<InstallId>? = null,
    val targetFilters: Set<KClass<out ExpendablesFilter>>? = null,
    val targetContents: Set<APath>? = null,
    val includeInaccessible: Boolean = true,
    val onlyInaccessible: Boolean = false,
    val useAutomation: Boolean = true,
    val isBackground: Boolean = false,
) : AppCleanerTask, Reportable {

    sealed interface Result : AppCleanerTask.Result

    @Parcelize
    data class Success(
        override val affectedSpace: Long,
        override val affectedPaths: Set<APath>,
    ) : Result, ReportDetails.AffectedSpace, ReportDetails.AffectedPaths {

        override val primaryInfo
            get() = caString {
                getQuantityString2(R.plurals.appcleaner_result_x_items_deleted, affectedCount)
            }

        override val secondaryInfo
            get() = caString {
                val (formatted, quantity) = ByteFormatter.formatSize(this, affectedSpace)
                getQuantityString2(
                    com.cleanerx.app.common.R.plurals.general_result_x_space_freed,
                    quantity,
                    formatted,
                )
            }

        override fun toString(): String {
            return "AppCleanerProcessingTask.Success($affectedSpace,${affectedPaths.size} items)"
        }
    }
}