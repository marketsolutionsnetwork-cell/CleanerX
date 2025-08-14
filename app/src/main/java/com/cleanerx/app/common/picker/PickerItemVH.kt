package com.cleanerx.app.common.picker

import android.view.ViewGroup
import androidx.core.view.isVisible
import coil.dispose
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.label
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.CommonPickerItemBinding


class PickerItemVH(parent: ViewGroup) :
    PickerAdapter.BaseVH<PickerItemVH.Item, CommonPickerItemBinding>(
        R.layout.common_picker_item,
        parent
    ) {

    override val viewBinding = lazy { CommonPickerItemBinding.bind(itemView) }

    override val onBindData: CommonPickerItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { wrapper ->
        val item = wrapper.item

        contentIcon.apply {
            if (item.parent == null) {
                setImageResource(R.drawable.ic_folder_home_24)
            } else {
                dispose()
                loadFilePreview(item.lookup)
            }
        }

        primary.text = when {
            item.parent == null -> item.lookup.path
            else -> item.lookup.name
        }
        secondary.text = item.dataArea.type.label.get(context)
        tertiary.text = when (item.lookup.fileType) {
            FileType.DIRECTORY -> getString(com.cleanerx.app.common.R.string.file_type_directory)
            FileType.FILE -> getString(com.cleanerx.app.common.R.string.file_type_file)
            FileType.SYMBOLIC_LINK -> getString(com.cleanerx.app.common.R.string.file_type_symbolic_link)
            FileType.UNKNOWN -> getString(com.cleanerx.app.common.R.string.file_type_unknown)
        }

        indicator.apply {
            isChecked = item.selected
            isVisible = item.selectable
            setOnClickListener { wrapper.onSelect?.invoke() }
        }

        root.setOnClickListener { wrapper.onItemClicked() }
    }

    data class Item(
        val item: PickerItem,
        val onItemClicked: () -> Unit,
        val onSelect: (() -> Unit)?,
    ) : PickerAdapter.Item {

        val path: APath
            get() = item.lookup.lookedUp

        override val stableId: Long = path.hashCode().toLong()
    }

}