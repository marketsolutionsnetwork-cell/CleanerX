package com.cleanerx.app.analyzer.core.device

import com.cleanerx.app.analyzer.core.AnalyzerTask
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import kotlinx.parcelize.Parcelize

@Parcelize
data class DeviceStorageScanTask(
    val flag: Boolean = true,
) : AnalyzerTask {

    @Parcelize
    data class Result(
        private val itemCount: Int,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.cleanerx.app.common.R.string.general_result_success_message.toCaString()
    }
}