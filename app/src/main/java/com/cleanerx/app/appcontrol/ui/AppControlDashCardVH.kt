package com.cleanerx.app.appcontrol.ui

import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.databinding.AppcontrolDashboardItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter


class AppControlDashCardVH(parent: ViewGroup) :
    DashboardAdapter.BaseVH<AppControlDashCardVH.Item, AppcontrolDashboardItemBinding>(
        R.layout.appcontrol_dashboard_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolDashboardItemBinding.bind(itemView) }

    override val onBindData: AppcontrolDashboardItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        toolLoadingIndicator.isGone = !item.isInitializing
        viewAction.isEnabled = !item.isInitializing
        root.apply {
            setOnClickListener { item.onViewDetails() }
            isClickable = !item.isInitializing
        }
    }

    data class Item(
        val data: AppControl.Data?,
        val isInitializing: Boolean,
        val progress: Progress.Data?,
        val onViewDetails: () -> Unit,
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}