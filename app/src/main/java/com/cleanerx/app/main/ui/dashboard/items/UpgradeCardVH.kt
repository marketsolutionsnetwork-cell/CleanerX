package com.cleanerx.app.main.ui.dashboard.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DashboardUpgradeItemBinding
import com.cleanerx.app.main.ui.dashboard.DashboardAdapter


class UpgradeCardVH(parent: ViewGroup) :
    DashboardAdapter.BaseVH<UpgradeCardVH.Item, DashboardUpgradeItemBinding>(
        R.layout.dashboard_upgrade_item,
        parent
    ) {

    override val viewBinding = lazy { DashboardUpgradeItemBinding.bind(itemView) }

    override val onBindData: DashboardUpgradeItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

        root.setOnClickListener { item.onUpgrade() }
    }

    data class Item(
        val onUpgrade: () -> Unit,
    ) : DashboardAdapter.Item {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

}