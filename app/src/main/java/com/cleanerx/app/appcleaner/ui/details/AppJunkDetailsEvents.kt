package com.cleanerx.app.appcleaner.ui.details

import com.cleanerx.app.appcleaner.core.tasks.AppCleanerTask

sealed class AppJunkDetailsEvents {
    data class TaskResult(val result: AppCleanerTask.Result) : AppJunkDetailsEvents()
}
