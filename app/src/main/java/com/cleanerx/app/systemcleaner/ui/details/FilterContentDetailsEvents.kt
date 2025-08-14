package com.cleanerx.app.systemcleaner.ui.details

import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerTask

sealed class FilterContentDetailsEvents {
    data class TaskResult(val result: SystemCleanerTask.Result) : FilterContentDetailsEvents()
}
