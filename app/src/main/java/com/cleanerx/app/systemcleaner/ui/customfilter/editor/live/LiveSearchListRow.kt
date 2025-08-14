package com.cleanerx.app.systemcleaner.ui.customfilter.editor.live

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.iconRes
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.SystemcleanerCustomfilterEditorLivesearchItemBinding


class LiveSearchListRow(parent: ViewGroup) :
    LiveSearchListAdapter.BaseVH<LiveSearchListRow.Item, SystemcleanerCustomfilterEditorLivesearchItemBinding>(
        R.layout.systemcleaner_customfilter_editor_livesearch_item,
        parent
    ) {

    override val viewBinding = lazy { SystemcleanerCustomfilterEditorLivesearchItemBinding.bind(itemView) }

    override val onBindData: SystemcleanerCustomfilterEditorLivesearchItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        icon.setImageResource(item.lookup.fileType.iconRes)
        primary.text = item.lookup.userReadablePath.get(context)
    }

    data class Item(
        val lookup: APathLookup<*>,
    ) : LiveSearchListAdapter.Item {
        override val stableId: Long = lookup.path.hashCode().toLong()
    }

}