package com.cleanerx.app.automation.core.errors

import com.cleanerx.app.R
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

open class AutomationNotEnabledException(
    override val message: String = "Accessibility service is not enabled"
) : AutomationUnavailableException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_not_enabled_title.toCaString(),
        description = R.string.automation_error_not_enabled_body.toCaString(),
    )

}