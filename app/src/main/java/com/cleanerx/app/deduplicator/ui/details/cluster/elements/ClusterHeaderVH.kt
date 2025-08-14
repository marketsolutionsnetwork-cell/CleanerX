package com.cleanerx.app.deduplicator.ui.details.cluster.elements

import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.databinding.DeduplicatorClusterElementHeaderBinding
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.scanner.checksum.ChecksumDuplicate
import com.cleanerx.app.deduplicator.core.scanner.phash.PHashDuplicate
import com.cleanerx.app.deduplicator.ui.details.cluster.ClusterAdapter


class ClusterHeaderVH(parent: ViewGroup) :
    ClusterAdapter.BaseVH<ClusterHeaderVH.Item, DeduplicatorClusterElementHeaderBinding>(
        R.layout.deduplicator_cluster_element_header,
        parent
    ), ClusterAdapter.ClusterItem.VH {

    override val viewBinding = lazy { DeduplicatorClusterElementHeaderBinding.bind(itemView) }

    override val onBindData: DeduplicatorClusterElementHeaderBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val cluster = item.cluster

        methodChecksumCount.text = context.getQuantityString2(
            com.cleanerx.app.common.R.plurals.result_x_files,
            cluster.groups.filterIsInstance<ChecksumDuplicate.Group>().sumOf { it.count }
        )

        methodPhashValue.text = context.getQuantityString2(
            com.cleanerx.app.common.R.plurals.result_x_files,
            cluster.groups.filterIsInstance<PHashDuplicate.Group>().sumOf { it.count }
        )

        sizeValue.text = Formatter.formatShortFileSize(context, cluster.totalSize)

        deleteAction.setOnClickListener { item.onDeleteAllClicked(item) }
        excludeAction.setOnClickListener { item.onExcludeClicked(item) }
    }

    data class Item(
        override val cluster: Duplicate.Cluster,
        val onDeleteAllClicked: (Item) -> Unit,
        val onExcludeClicked: (Item) -> Unit,
    ) : ClusterAdapter.ClusterItem, SelectableItem {

        override val itemSelectionKey: String? = null

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}