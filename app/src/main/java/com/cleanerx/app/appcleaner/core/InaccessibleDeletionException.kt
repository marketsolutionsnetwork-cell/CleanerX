package com.cleanerx.app.appcleaner.core

import androidx.navigation.Navigation
import com.cleanerx.app.MainDirections
import com.cleanerx.app.R
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError
import com.cleanerx.app.setup.SetupModule
import com.cleanerx.app.setup.SetupScreenOptions

class InaccessibleDeletionException(
    override val cause: Throwable
) : IllegalStateException(), HasLocalizedError {

    // TODO how can we get webpage tool and nav actions executed here?
    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.appcleaner_automation_unavailable_title.toCaString(),
        description = caString {
            val sb = StringBuilder()
            sb.append(it.getString(R.string.appcleaner_automation_unavailable_body))
            if (cause is HasLocalizedError) {
                sb.append("\n\n")
                sb.append(cause.getLocalizedError().description.get(it))
            }
            sb.toString()
        },
        fixActionLabel = R.string.setup_title.toCaString(),
        fixAction = {
            val navController = Navigation.findNavController(it, R.id.nav_host)
            navController.navigate(
                MainDirections.goToSetup(
                    options = SetupScreenOptions(
                        isOnboarding = false,
                        showCompleted = true,
                        typeFilter = setOf(SetupModule.Type.AUTOMATION),
                    )
                )
            )
        },
    )

}