package com.cleanerx.app.appcleaner.core.automation.specs.hyperos

import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri
import com.cleanerx.app.R
import com.cleanerx.app.automation.core.errors.InvalidSystemStateException
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

class SecurityCenterMissingPermissionException(
    message: String = "App `com.miui.securitycenter` is missing the GET_USAGE_STATS permission."
) : InvalidSystemStateException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcleaner_automation_error_securitycenter_permission_title.toCaString(),
        description = R.string.appcleaner_automation_error_securitycenter_permission_body.toCaString(),
        fixActionLabel = com.cleanerx.app.common.R.string.general_grant_access_action.toCaString(),
        fixAction = {
            try {
                it.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } catch (e: Exception) {
                e.asLog()
            }
        },
        infoActionLabel = com.cleanerx.app.common.R.string.general_help_action.toCaString(),
        infoAction = {
            try {
                val url = "https://github.com/marketsolutionsnetwork-cell/CleanerX/wiki/AppCleaner#commiuisecuritycenter".toUri()
                val intent = Intent(Intent.ACTION_VIEW, url).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                it.startActivity(intent)
            } catch (e: Exception) {
                e.asLog()
            }
        }
    )
}
