package com.cleanerx.app.analyzer.core.storage

import com.cleanerx.app.analyzer.core.AnalyzerTask
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.storage.StorageId
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppDeepScanTask(
    val storageId: StorageId,
    val installId: InstallId,
) : AnalyzerTask {

    @Parcelize
    data class Result(
        private val success: Boolean,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.cleanerx.app.common.R.string.general_result_success_message.toCaString()
    }
}