package com.cleanerx.app.deduplicator.ui.details

import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorTask

sealed class DeduplicatorDetailsEvents {
    data class TaskResult(val result: DeduplicatorTask.Result) : DeduplicatorDetailsEvents()
}
