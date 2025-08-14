package com.cleanerx.app.common.debug.autoreport

import android.app.Application
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.SDMId
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.common.debug.AutomaticBugReporter
import com.cleanerx.app.common.debug.DebugSettings
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.main.core.GeneralSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GooglePlayReporting @Inject constructor(
    @ApplicationContext private val context: Context,
    private val generalSettings: GeneralSettings,
    private val debugSettings: DebugSettings,
    private val sdmId: SDMId,
) : AutomaticBugReporter {

    override fun setup(application: Application) {
        val isEnabled = generalSettings.isBugReporterEnabled.valueBlocking
        log(TAG) { "setup(): isEnabled=$isEnabled" }

        // NOOP
    }

    override fun leaveBreadCrumb(crumb: String) {
        // NOOP
    }

    override fun notify(throwable: Throwable) {
        // NOOP
    }

    companion object {
        private val TAG = logTag("Debug", "GooglePlayReporting")
    }
}