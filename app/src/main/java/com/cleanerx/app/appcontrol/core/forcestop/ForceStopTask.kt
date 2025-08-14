package com.cleanerx.app.appcontrol.core.forcestop

import com.cleanerx.app.appcontrol.core.AppControlTask
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.stats.core.AffectedPkg
import com.cleanerx.app.stats.core.ReportDetails
import com.cleanerx.app.stats.core.Reportable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ForceStopTask(
    val targets: Set<InstallId> = emptySet(),
) : AppControlTask, Reportable {

    @Parcelize
    data class Result(
        val success: Set<InstallId>,
        val failed: Set<InstallId>,
    ) : AppControlTask.Result, ReportDetails.AffectedPkgs {

        override val affectedPkgs: Map<Pkg.Id, AffectedPkg.Action>
            get() = success.associate { it.pkgId to AffectedPkg.Action.STOPPED }

        val isSuccess: Boolean
            get() = success.isNotEmpty() && failed.isEmpty()

        override val primaryInfo: CaString
            get() = caString {
                getQuantityString2(com.cleanerx.app.R.plurals.appcontrol_force_stop_result_message_x, success.size)
            }

        override val secondaryInfo: CaString?
            get() = failed.takeIf { it.isNotEmpty() }?.let {
                caString {
                    getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_failed, failed.size)
                }
            }
    }
}