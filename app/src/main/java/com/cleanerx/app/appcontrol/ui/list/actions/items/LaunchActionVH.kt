package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionLaunchItemBinding


class LaunchActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<LaunchActionVH.Item, AppcontrolActionLaunchItemBinding>(
        R.layout.appcontrol_action_launch_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionLaunchItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionLaunchItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appInfo = item.appInfo

        itemView.setOnClickListener { item.onLaunch(appInfo) }
    }

    data class Item(
        val appInfo: AppInfo,
        val onLaunch: (AppInfo) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}