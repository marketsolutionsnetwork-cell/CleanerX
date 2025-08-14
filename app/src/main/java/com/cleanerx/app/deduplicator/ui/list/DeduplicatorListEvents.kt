package com.cleanerx.app.deduplicator.ui.list

import com.cleanerx.app.common.previews.PreviewOptions
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorTask

sealed class DeduplicatorListEvents {
    data class ConfirmDeletion(
        val items: Collection<DeduplicatorListAdapter.Item>,
        val allowDeleteAll: Boolean = false,
    ) : DeduplicatorListEvents()

    data class ConfirmDupeDeletion(
        val items: Collection<DeduplicatorListLinearSubAdapter.Item>,
    ) : DeduplicatorListEvents()

    data class TaskResult(val result: DeduplicatorTask.Result) : DeduplicatorListEvents()
    data class ExclusionsCreated(val count: Int) : DeduplicatorListEvents()

    data class PreviewEvent(val options: PreviewOptions) : DeduplicatorListEvents()
}
