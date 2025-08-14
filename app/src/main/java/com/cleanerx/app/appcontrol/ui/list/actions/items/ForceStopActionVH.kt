package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionForcestopItemBinding


class ForceStopActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<ForceStopActionVH.Item, AppcontrolActionForcestopItemBinding>(
        R.layout.appcontrol_action_forcestop_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionForcestopItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionForcestopItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appInfo = item.appInfo

        itemView.setOnClickListener { item.onForceStop(appInfo) }
    }

    data class Item(
        val appInfo: AppInfo,
        val onForceStop: (AppInfo) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}