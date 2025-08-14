package com.cleanerx.app.systemcleaner.ui.details.filtercontent.elements

import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.SystemcleanerFiltercontentElementHeaderBinding
import com.cleanerx.app.systemcleaner.core.FilterContent
import com.cleanerx.app.systemcleaner.ui.details.filtercontent.FilterContentElementsAdapter


class FilterContentElementHeaderVH(parent: ViewGroup) :
    FilterContentElementsAdapter.BaseVH<FilterContentElementHeaderVH.Item, SystemcleanerFiltercontentElementHeaderBinding>(
        R.layout.systemcleaner_filtercontent_element_header,
        parent
    ) {

    override val viewBinding = lazy { SystemcleanerFiltercontentElementHeaderBinding.bind(itemView) }

    override val onBindData: SystemcleanerFiltercontentElementHeaderBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val fc = item.filterContent
        icon.setImageDrawable(fc.icon.get(context))
        typeValue.text = fc.label.get(context)
        countValue.text = context.getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_items, fc.items.size)
        sizeVaule.text = Formatter.formatFileSize(context, fc.size)
        descriptionValue.text = fc.description.get(context)

        deleteAction.setOnClickListener { item.onDeleteAllClicked(item) }
        excludeAction.setOnClickListener { item.onExcludeClicked(item) }
    }

    data class Item(
        val filterContent: FilterContent,
        val onDeleteAllClicked: (Item) -> Unit,
        val onExcludeClicked: (Item) -> Unit,
    ) : FilterContentElementsAdapter.Item {
        override val itemSelectionKey: String? = null
        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}