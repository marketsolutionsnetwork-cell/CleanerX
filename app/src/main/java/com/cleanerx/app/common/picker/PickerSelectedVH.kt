package com.cleanerx.app.common.picker

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.iconRes
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.CommonPickerSelectedItemBinding


class PickerSelectedVH(parent: ViewGroup) :
    PickerSelectedAdapter.BaseVH<PickerSelectedVH.Item, CommonPickerSelectedItemBinding>(
        R.layout.common_picker_selected_item,
        parent
    ) {

    override val viewBinding = lazy { CommonPickerSelectedItemBinding.bind(itemView) }

    override val onBindData: CommonPickerSelectedItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        icon.setImageResource(item.lookup.fileType.iconRes)
        primary.text = item.lookup.userReadablePath.get(context)
        removeAction.setOnClickListener { item.onRemove() }
    }

    data class Item(
        val lookup: APathLookup<*>,
        val onRemove: () -> Unit,
    ) : PickerSelectedAdapter.Item {
        override val stableId: Long = lookup.path.hashCode().toLong()
    }

}