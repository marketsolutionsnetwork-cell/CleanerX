package com.cleanerx.app.exclusion.ui.list.types

import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.ExclusionListItemSegmentBinding
import com.cleanerx.app.exclusion.core.types.SegmentExclusion
import com.cleanerx.app.exclusion.ui.list.ExclusionListAdapter


class SegmentExclusionVH(parent: ViewGroup) :
    ExclusionListAdapter.BaseVH<SegmentExclusionVH.Item, ExclusionListItemSegmentBinding>(
        R.layout.exclusion_list_item_segment,
        parent
    ) {
    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { ExclusionListItemSegmentBinding.bind(itemView) }

    override val onBindData: ExclusionListItemSegmentBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val excl = item.exclusion
        primary.text = excl.label.get(context)
        tagDefault.isVisible = item.isDefault
        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        override val exclusion: SegmentExclusion,
        val onItemClick: (Item) -> Unit,
        override val isDefault: Boolean,
    ) : ExclusionListAdapter.Item {
        override val stableId: Long = exclusion.hashCode().toLong()
        override val itemSelectionKey: String = exclusion.id
    }

}