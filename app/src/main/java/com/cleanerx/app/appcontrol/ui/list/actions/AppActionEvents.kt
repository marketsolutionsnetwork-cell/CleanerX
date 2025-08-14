package com.cleanerx.app.appcontrol.ui.list.actions

import android.content.Intent
import com.cleanerx.app.appcontrol.core.AppControlTask
import com.cleanerx.app.appcontrol.core.AppInfo

sealed class AppActionEvents {
    data class SelectExportPath(
        val appInfo: AppInfo,
        val intent: Intent,
    ) : AppActionEvents()

    data class ShowResult(
        val result: AppControlTask.Result,
    ) : AppActionEvents()
}
