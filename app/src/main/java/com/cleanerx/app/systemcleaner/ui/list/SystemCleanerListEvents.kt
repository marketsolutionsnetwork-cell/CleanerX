package com.cleanerx.app.systemcleaner.ui.list

import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerTask

sealed class SystemCleanerListEvents {
    data class ConfirmDeletion(val items: Collection<SystemCleanerListAdapter.Item>) : SystemCleanerListEvents()
    data class TaskResult(val result: SystemCleanerTask.Result) : SystemCleanerListEvents()
}
