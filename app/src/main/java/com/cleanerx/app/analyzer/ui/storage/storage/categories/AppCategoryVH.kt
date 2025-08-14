package com.cleanerx.app.analyzer.ui.storage.storage.categories

import android.text.format.Formatter
import android.view.ViewGroup
import androidx.core.view.isInvisible
import com.cleanerx.app.R
import com.cleanerx.app.analyzer.core.device.DeviceStorage
import com.cleanerx.app.analyzer.core.storage.categories.AppCategory
import com.cleanerx.app.analyzer.ui.storage.storage.StorageContentAdapter
import com.cleanerx.app.common.ByteFormatter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AnalyzerStorageVhAppsBinding
import kotlin.math.roundToInt


class AppCategoryVH(parent: ViewGroup) :
    StorageContentAdapter.BaseVH<AppCategoryVH.Item, AnalyzerStorageVhAppsBinding>(
        R.layout.analyzer_storage_vh_apps,
        parent
    ) {

    override val viewBinding = lazy { AnalyzerStorageVhAppsBinding.bind(itemView) }

    override val onBindData: AnalyzerStorageVhAppsBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val storage = item.storage
        val content = item.content

        val usedText = Formatter.formatShortFileSize(context, content.spaceUsed)
        val totalPercent = ((content.spaceUsed / storage.spaceUsed.toDouble()) * 100).toInt()

        usedSpace.apply {
            text = if (content.setupIncomplete) {
                getString(R.string.analyzer_storage_content_type_app_setup_incomplete_hint)
            } else {
                getQuantityString(
                    R.plurals.analyzer_space_used,
                    ByteFormatter.stripSizeUnit(usedText)?.roundToInt() ?: 1,
                    usedText
                )
            }
        }
        progress.apply {
            isInvisible = content.setupIncomplete
            progress = totalPercent
        }

        root.setOnClickListener { item.onItemClicked(content) }
    }

    data class Item(
        val storage: DeviceStorage,
        val content: AppCategory,
        val onItemClicked: (AppCategory) -> Unit,
    ) : StorageContentAdapter.Item {

        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}