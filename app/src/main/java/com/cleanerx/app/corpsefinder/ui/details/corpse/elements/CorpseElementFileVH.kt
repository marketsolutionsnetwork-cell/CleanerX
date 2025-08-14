package com.cleanerx.app.corpsefinder.ui.details.corpse.elements

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.files.joinSegments
import com.cleanerx.app.common.files.removePrefix
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.corpsefinder.core.Corpse
import com.cleanerx.app.corpsefinder.ui.details.corpse.CorpseElementsAdapter
import com.cleanerx.app.databinding.CorpsefinderCorpseElementFileBinding


class CorpseElementFileVH(parent: ViewGroup) :
    CorpseElementsAdapter.BaseVH<CorpseElementFileVH.Item, CorpsefinderCorpseElementFileBinding>(
        R.layout.corpsefinder_corpse_element_file,
        parent
    ), SelectableVH {

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { CorpsefinderCorpseElementFileBinding.bind(itemView) }

    override val onBindData: CorpsefinderCorpseElementFileBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item

        icon.loadFilePreview(item.lookup)

        val prefixFree = item.lookup.lookedUp.removePrefix(item.corpse.lookup)
        primary.text = prefixFree.joinSegments("/")

        size.apply {
            text = Formatter.formatShortFileSize(context, item.lookup.size)
            isGone = item.lookup.fileType != FileType.FILE
        }

        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        val corpse: Corpse,
        val lookup: APathLookup<*>,
        val onItemClick: (Item) -> Unit,
    ) : CorpseElementsAdapter.Item, SelectableItem {

        override val itemSelectionKey: String
            get() = lookup.toString()

        override val stableId: Long = lookup.hashCode().toLong()
    }

}