package com.cleanerx.app.appcleaner.ui.details.appjunk.elements

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.AppJunk
import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.appcleaner.ui.details.appjunk.AppJunkElementsAdapter
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.databinding.AppcleanerAppjunkElementFileBinding
import kotlin.reflect.KClass


class AppJunkElementFileVH(parent: ViewGroup) :
    AppJunkElementsAdapter.BaseVH<AppJunkElementFileVH.Item, AppcleanerAppjunkElementFileBinding>(
        R.layout.appcleaner_appjunk_element_file,
        parent
    ), SelectableVH {

    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { AppcleanerAppjunkElementFileBinding.bind(itemView) }

    override val onBindData: AppcleanerAppjunkElementFileBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item

        icon.loadFilePreview(item.match.lookup)

        primary.text = item.match.lookup.userReadablePath.get(context)

        size.apply {
            text = Formatter.formatShortFileSize(context, item.match.expectedGain)
            isGone = item.match.lookup.fileType != FileType.FILE
        }

        root.setOnClickListener { item.onItemClick(item) }
    }

    data class Item(
        val appJunk: AppJunk,
        val category: KClass<out ExpendablesFilter>,
        val match: ExpendablesFilter.Match,
        val onItemClick: (Item) -> Unit,
    ) : AppJunkElementsAdapter.Item {

        override val itemSelectionKey: String = match.lookup.path
        override val stableId: Long = match.lookup.hashCode().toLong()
    }

}