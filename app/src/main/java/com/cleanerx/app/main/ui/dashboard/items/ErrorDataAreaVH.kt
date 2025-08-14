package com.cleanerx.app.main.ui.dashboard.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.DataAreaManager
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DashboardErrorDataareaItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter


class ErrorDataAreaVH(parent: ViewGroup) :
    DashboardAdapter.BaseVH<ErrorDataAreaVH.Item, DashboardErrorDataareaItemBinding>(
        R.layout.dashboard_error_dataarea_item,
        parent
    ) {

    override val viewBinding = lazy { DashboardErrorDataareaItemBinding.bind(itemView) }

    override val onBindData: DashboardErrorDataareaItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        checkAction.setOnClickListener { item.onReload() }
    }

    data class Item(
        val state: DataAreaManager.State,
        val onReload: () -> Unit,
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}