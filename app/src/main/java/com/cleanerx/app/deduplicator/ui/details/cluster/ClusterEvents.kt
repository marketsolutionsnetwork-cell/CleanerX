package com.cleanerx.app.deduplicator.ui.details.cluster

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.previews.PreviewOptions

sealed class ClusterEvents {
    data class ConfirmDeletion(
        val items: Collection<ClusterAdapter.Item>,
        val allowDeleteAll: Boolean
    ) : ClusterEvents()

    data class OpenDuplicate(val lookup: APathLookup<*>) : ClusterEvents()

    data class ViewDuplicate(val options: PreviewOptions) : ClusterEvents()
}
