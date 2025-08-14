package com.cleanerx.app.analyzer.ui

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.analyzer.core.Analyzer
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.databinding.AnalyzerDashboardItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter


class AnalyzerDashCardVH(parent: ViewGroup) :
    DashboardAdapter.BaseVH<AnalyzerDashCardVH.Item, AnalyzerDashboardItemBinding>(
        R.layout.analyzer_dashboard_item,
        parent
    ) {

    override val viewBinding = lazy { AnalyzerDashboardItemBinding.bind(itemView) }

    override val onBindData: AnalyzerDashboardItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        root.setOnClickListener { item.onViewDetails() }
    }

    data class Item(
        val data: Analyzer.Data?,
        val progress: Progress.Data?,
        val onViewDetails: () -> Unit,
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}