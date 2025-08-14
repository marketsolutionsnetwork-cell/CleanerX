package com.cleanerx.app.corpsefinder.ui.details

import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderTask

sealed class CorpseDetailsEvents {
    data class TaskResult(val result: CorpseFinderTask.Result) : CorpseDetailsEvents()
}
