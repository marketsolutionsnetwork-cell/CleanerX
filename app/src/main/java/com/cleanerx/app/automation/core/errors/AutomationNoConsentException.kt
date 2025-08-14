package com.cleanerx.app.automation.core.errors

import androidx.navigation.Navigation
import com.cleanerx.app.MainDirections
import com.cleanerx.app.R
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError
import com.cleanerx.app.setup.SetupModule
import com.cleanerx.app.setup.SetupScreenOptions

open class AutomationNoConsentException(
    override val message: String = "User has not consented to accessibility service being used"
) : AutomationUnavailableException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_no_consent_title.toCaString(),
        description = R.string.automation_error_no_consent_body.toCaString(),
        fixActionLabel = R.string.setup_title.toCaString(),
        fixAction = {
            val navController = Navigation.findNavController(it, R.id.nav_host)
            val options = SetupScreenOptions(showCompleted = true, typeFilter = setOf(SetupModule.Type.AUTOMATION))
            navController.navigate(MainDirections.goToSetup(options = options))
        }
    )

}