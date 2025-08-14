package com.cleanerx.app.appcleaner.ui.details.appjunk.elements

import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.AppJunk
import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.appcleaner.ui.descriptionRes
import com.cleanerx.app.appcleaner.ui.details.appjunk.AppJunkElementsAdapter
import com.cleanerx.app.appcleaner.ui.iconsRes
import com.cleanerx.app.appcleaner.ui.labelRes
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcleanerAppjunkElementFileCategoryBinding
import kotlin.reflect.KClass


class AppJunkElementFileCategoryVH(parent: ViewGroup) :
    AppJunkElementsAdapter.BaseVH<AppJunkElementFileCategoryVH.Item, AppcleanerAppjunkElementFileCategoryBinding>(
        R.layout.appcleaner_appjunk_element_file_category,
        parent
    ) {

    override val viewBinding = lazy { AppcleanerAppjunkElementFileCategoryBinding.bind(itemView) }

    override val onBindData: AppcleanerAppjunkElementFileCategoryBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        icon.setImageResource(item.category.iconsRes)
        primary.text = getString(item.category.labelRes)
        secondary.apply {
            text = Formatter.formatFileSize(context, item.matches.sumOf { it.expectedGain })
            append(
                " (${
                    context.getQuantityString2(
                        com.cleanerx.app.common.R.plurals.result_x_items,
                        item.matches.size
                    )
                })"
            )
        }
        description.text = getString(item.category.descriptionRes)

        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        val appJunk: AppJunk,
        val category: KClass<out ExpendablesFilter>,
        val matches: Collection<ExpendablesFilter.Match>,
        val onItemClick: (Item) -> Unit,
    ) : AppJunkElementsAdapter.Item {

        override val itemSelectionKey: String? = null
        override val stableId: Long = category.hashCode().toLong()
    }

}