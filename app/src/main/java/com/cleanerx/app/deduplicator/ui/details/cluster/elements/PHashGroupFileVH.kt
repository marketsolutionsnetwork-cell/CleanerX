package com.cleanerx.app.deduplicator.ui.details.cluster.elements

import android.text.format.Formatter
import android.view.ViewGroup
import coil.transform.RoundedCornersTransformation
import com.cleanerx.app.R
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.databinding.DeduplicatorClusterElementPhashgroupFileBinding
import com.cleanerx.app.deduplicator.core.scanner.phash.PHashDuplicate
import com.cleanerx.app.deduplicator.ui.details.cluster.ClusterAdapter


class PHashGroupFileVH(parent: ViewGroup) :
    ClusterAdapter.BaseVH<PHashGroupFileVH.Item, DeduplicatorClusterElementPhashgroupFileBinding>(
        R.layout.deduplicator_cluster_element_phashgroup_file,
        parent
    ), ClusterAdapter.DuplicateItem.VH, SelectableVH {

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { DeduplicatorClusterElementPhashgroupFileBinding.bind(itemView) }

    override val onBindData: DeduplicatorClusterElementPhashgroupFileBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val dupe = item.duplicate

        previewImage.loadFilePreview(dupe.lookup) {
            transformations(RoundedCornersTransformation(36F))
        }
        previewImage.setOnClickListener { item.onPreviewClick(item) }
        primary.text = dupe.lookup.userReadablePath.get(context)
        secondary.text = String.format("%.2f%%", dupe.similarity * 100)
        sizeValue.text = Formatter.formatShortFileSize(context, dupe.size)

        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        override val duplicate: PHashDuplicate,
        val onItemClick: (Item) -> Unit,
        val onPreviewClick: (Item) -> Unit,
    ) : ClusterAdapter.DuplicateItem, SelectableItem {

        override val itemSelectionKey: String
            get() = duplicate.lookup.toString()

        override val stableId: Long = itemSelectionKey.hashCode().toLong()
    }

}