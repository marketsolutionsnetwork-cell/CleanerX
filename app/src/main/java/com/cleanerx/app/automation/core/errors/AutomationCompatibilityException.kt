package com.cleanerx.app.automation.core.errors

import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import com.cleanerx.app.R
import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError
import com.cleanerx.app.common.error.asErrorDialogBuilder

open class AutomationCompatibilityException(
    override val message: String = "Cleanerx couldn’t figure out the screen layout. If this keeps happening, your language or setup might not be fully supported. Check for updates or reach out to me so I can fix it."
) : AutomationException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_compatibility_title.toCaString(),
        description = caString {
            """
                ${getString(R.string.automation_error_compatibility_body)}
                
               
                ${getString(com.cleanerx.app.common.R.string.general_information_for_the_developer)}:
                v${BuildConfigWrap.VERSION_NAME} (${BuildConfigWrap.VERSION_CODE}) ${BuildConfigWrap.FLAVOR} [${BuildConfigWrap.BUILD_TYPE}]
                ${Build.FINGERPRINT}
            """.trimIndent()
        },
        infoActionLabel = com.cleanerx.app.common.R.string.general_error_report_bug_action.toCaString(),
        infoAction = {
            try {
                val url = "https://github.com/d4rken-org/sdmaid-se/wiki/Bugs".toUri()
                val intent = Intent(Intent.ACTION_VIEW, url).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                it.startActivity(intent)
            } catch (e: Exception) {
                e.asErrorDialogBuilder(it).show()
            }
        }
    )

}