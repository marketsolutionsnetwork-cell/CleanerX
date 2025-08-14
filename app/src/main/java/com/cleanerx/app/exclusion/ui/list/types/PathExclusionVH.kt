package com.cleanerx.app.exclusion.ui.list.types

import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.ExclusionListItemPathBinding
import com.cleanerx.app.exclusion.core.types.PathExclusion
import com.cleanerx.app.exclusion.ui.list.ExclusionListAdapter


class PathExclusionVH(parent: ViewGroup) :
    ExclusionListAdapter.BaseVH<PathExclusionVH.Item, ExclusionListItemPathBinding>(
        R.layout.exclusion_list_item_path,
        parent
    ) {

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { ExclusionListItemPathBinding.bind(itemView) }

    override val onBindData: ExclusionListItemPathBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        item.lookup?.let { icon.loadFilePreview(it) }
        primary.text = item.exclusion.label.get(context)
        tagDefault.isVisible = item.isDefault
        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        val lookup: APathLookup<*>?,
        override val exclusion: PathExclusion,
        val onItemClick: (Item) -> Unit,
        override val isDefault: Boolean,
    ) : ExclusionListAdapter.Item {
        override val stableId: Long = exclusion.hashCode().toLong()
        override val itemSelectionKey: String = exclusion.id
    }

}