package com.cleanerx.app.systemcleaner.core.filter

import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError
import com.cleanerx.app.common.error.localized

class SystemCleanerFilterException(
    val filter: SystemCleanerFilter,
    override val cause: Throwable
) : Exception(), HasLocalizedError {

    override val message: String
        get() = "SystemCleaner filter failed: $filter"

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = com.cleanerx.app.common.R.string.general_error_label.toCaString(),
        description = caString {
            val subReason = cause.localized(it).asText().get(it)
            "SystemCleaner filter failed: $filter.\n\n$subReason"
        }
    )
}