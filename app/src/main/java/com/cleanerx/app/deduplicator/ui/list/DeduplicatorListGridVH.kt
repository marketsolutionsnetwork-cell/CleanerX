package com.cleanerx.app.deduplicator.ui.list

import android.graphics.Bitmap
import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.databinding.DeduplicatorListGridItemBinding
import com.cleanerx.app.deduplicator.core.Duplicate


class DeduplicatorListGridVH(parent: ViewGroup) :
    DeduplicatorListAdapter.BaseVH<DeduplicatorListGridVH.Item, DeduplicatorListGridItemBinding>(
        R.layout.deduplicator_list_grid_item,
        parent
    ), SelectableVH {

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { DeduplicatorListGridItemBinding.bind(itemView) }

    override val onBindData: DeduplicatorListGridItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val cluster = item.cluster

        previewImage.apply {
            loadFilePreview(cluster.previewFile) {
                // Exception java.lang.IllegalArgumentException: Software rendering doesn't support hardware bitmaps
                bitmapConfig(Bitmap.Config.ARGB_8888)
            }
        }

        primary.text = Formatter.formatShortFileSize(context, cluster.totalSize)
        secondary.text = context.getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_items, cluster.count)

        matchTypeChecksum.isVisible = item.cluster.types.contains(Duplicate.Type.CHECKSUM)
        matchTypePhash.isVisible = item.cluster.types.contains(Duplicate.Type.PHASH)

        previewAction.setOnClickListener { item.onPreviewClicked(item) }
        footerContainer.setOnClickListener { item.onFooterClicked(item) }
        root.setOnClickListener { item.onItemClicked(item) }
    }

    data class Item(
        override val cluster: Duplicate.Cluster,
        val onItemClicked: (Item) -> Unit,
        val onFooterClicked: (Item) -> Unit,
        val onPreviewClicked: (Item) -> Unit,
    ) : DeduplicatorListAdapter.Item {

        override val itemSelectionKey: String
            get() = cluster.identifier.toString()

        override val stableId: Long = cluster.identifier.hashCode().toLong()
    }

}