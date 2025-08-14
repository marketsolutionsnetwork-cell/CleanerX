package com.cleanerx.app.appcleaner.core.automation.errors

import com.cleanerx.app.R
import com.cleanerx.app.automation.core.errors.PlanAbortException
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

class LockedAppCacheException(
    message: String,
) : PlanAbortException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcleaner_automation_error_locked_appcache_title.toCaString(),
        description = R.string.appcleaner_automation_error_locked_appcache_body.toCaString()
    )
}
