package com.cleanerx.app.analyzer.ui.storage.content

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isGone
import coil.dispose
import com.cleanerx.app.R
import com.cleanerx.app.analyzer.core.content.ContentItem
import com.cleanerx.app.common.coil.loadFilePreview
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.files.iconRes
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AnalyzerContentItemVhBinding


class ContentItemVH(parent: ViewGroup) :
    ContentAdapter.BaseVH<ContentItemVH.Item, AnalyzerContentItemVhBinding>(
        R.layout.analyzer_content_item_vh,
        parent
    ) {
    private var lastItem: Item? = null
    override val itemSelectionKey: String?
        get() = lastItem?.itemSelectionKey

    override fun updatedSelectionState(selected: Boolean) {
        itemView.isActivated = selected
    }

    override val viewBinding = lazy { AnalyzerContentItemVhBinding.bind(itemView) }

    override val onBindData: AnalyzerContentItemVhBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        lastItem = item
        val content = item.content

        contentIcon.apply {
            if (content.lookup != null) {
                loadFilePreview(content.lookup)
            } else {
                dispose()
                setImageResource(content.type.iconRes)
            }
        }

        primary.text = if (item.parent != null) {
            content.path.segments.drop(item.parent.path.segments.size).single()
        } else {
            content.label.get(context)
        }

        secondary.text = when {
            content.inaccessible -> content.size?.let {
                Formatter.formatShortFileSize(context, it)
            } ?: "?"

            content.type == FileType.DIRECTORY -> content.size?.let {
                val sizeFormatted = Formatter.formatShortFileSize(context, it)
                val itemsFormatted = getQuantityString(
                    com.cleanerx.app.common.R.plurals.result_x_items,
                    content.children.size
                )
                "$sizeFormatted ($itemsFormatted)"
            } ?: "?"

            else -> content.size?.let {
                Formatter.formatShortFileSize(context, it)
            } ?: "?"
        }

        tertiary.text = when (content.type) {
            FileType.DIRECTORY -> getString(com.cleanerx.app.common.R.string.file_type_directory)
            FileType.FILE -> getString(com.cleanerx.app.common.R.string.file_type_file)
            FileType.SYMBOLIC_LINK -> getString(com.cleanerx.app.common.R.string.file_type_symbolic_link)
            FileType.UNKNOWN -> getString(com.cleanerx.app.common.R.string.file_type_unknown)
        }

        progress.apply {
            isGone = item.parent?.size == null
            progress = (((content.size ?: 0L) / (item.parent?.size ?: 1L).toDouble()) * 100).toInt()
        }

        root.setOnClickListener { item.onItemClicked() }
    }

    data class Item(
        val parent: ContentItem?,
        val content: ContentItem,
        val onItemClicked: () -> Unit,
    ) : ContentAdapter.Item {

        override val stableId: Long = content.path.hashCode().toLong()
        override val itemSelectionKey: String = content.path.path
    }

}