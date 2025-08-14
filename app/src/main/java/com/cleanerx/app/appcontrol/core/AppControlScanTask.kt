package com.cleanerx.app.appcontrol.core

import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppControlScanTask(
    val pkgIdFilter: Set<Pkg.Id> = emptySet(),
    val refreshPkgCache: Boolean,
    val loadInfoScreenTime: Boolean,
    val loadInfoSize: Boolean,
    val loadInfoActive: Boolean,
) : AppControlTask {

    @Parcelize
    data class Result(
        private val itemCount: Int,
    ) : AppControlTask.Result {
        override val primaryInfo: CaString
            get() = com.cleanerx.app.common.R.string.general_result_success_message.toCaString()
    }
}