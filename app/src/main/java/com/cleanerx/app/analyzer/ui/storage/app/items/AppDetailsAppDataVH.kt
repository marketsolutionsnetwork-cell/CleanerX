package com.cleanerx.app.analyzer.ui.storage.app.items

import android.text.format.Formatter
import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.analyzer.core.content.ContentGroup
import com.cleanerx.app.analyzer.core.device.DeviceStorage
import com.cleanerx.app.analyzer.core.storage.categories.AppCategory
import com.cleanerx.app.analyzer.ui.storage.app.AppDetailsAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AnalyzerAppVhAppdataBinding


class AppDetailsAppDataVH(parent: ViewGroup) :
    AppDetailsAdapter.BaseVH<AppDetailsAppDataVH.Item, AnalyzerAppVhAppdataBinding>(
        R.layout.analyzer_app_vh_appdata,
        parent
    ) {

    override val viewBinding = lazy { AnalyzerAppVhAppdataBinding.bind(itemView) }

    override val onBindData: AnalyzerAppVhAppdataBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appCodeSize = item.group.groupSize

        primary.text = Formatter.formatShortFileSize(context, appCodeSize)

        root.setOnClickListener { item.onViewAction(item) }
    }

    data class Item(
        val storage: DeviceStorage,
        val pkgStat: AppCategory.PkgStat,
        val group: ContentGroup,
        val onViewAction: (Item) -> Unit,
    ) : AppDetailsAdapter.Item {

        override val stableId: Long = pkgStat.id.hashCode().toLong()
    }

}