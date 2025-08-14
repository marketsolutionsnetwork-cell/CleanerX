package com.cleanerx.app.analyzer.core.storage

import com.cleanerx.app.analyzer.core.AnalyzerTask
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.storage.StorageId
import kotlinx.parcelize.Parcelize

@Parcelize
data class StorageScanTask(
    val target: StorageId
) : AnalyzerTask {

    @Parcelize
    data class Result(
        private val itemCount: Int,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.cleanerx.app.common.R.string.general_result_success_message.toCaString()
    }
}