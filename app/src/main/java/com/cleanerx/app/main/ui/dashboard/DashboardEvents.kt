package com.cleanerx.app.main.ui.dashboard

import android.content.Intent
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerProcessingTask
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderDeleteTask
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorDeleteTask
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerProcessingTask

sealed interface DashboardEvents {

    data object TodoHint : DashboardEvents
    data object SetupDismissHint : DashboardEvents

    data class CorpseFinderDeleteConfirmation(
        val task: CorpseFinderDeleteTask,
    ) : DashboardEvents

    data class SystemCleanerDeleteConfirmation(
        val task: SystemCleanerProcessingTask,
    ) : DashboardEvents

    data class AppCleanerDeleteConfirmation(
        val task: AppCleanerProcessingTask,
    ) : DashboardEvents

    data class DeduplicatorDeleteConfirmation(
        val task: DeduplicatorDeleteTask,
        val clusters: List<Duplicate.Cluster>? = null,
    ) : DashboardEvents

    data class TaskResult(
        val result: SDMTool.Task.Result
    ) : DashboardEvents

    data class OpenIntent(val intent: Intent) : DashboardEvents
}