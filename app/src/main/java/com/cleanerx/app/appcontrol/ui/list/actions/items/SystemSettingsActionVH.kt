package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionSystemSettingsItemBinding


class SystemSettingsActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<SystemSettingsActionVH.Item, AppcontrolActionSystemSettingsItemBinding>(
        R.layout.appcontrol_action_system_settings_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionSystemSettingsItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionSystemSettingsItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appInfo = item.appInfo

        itemView.setOnClickListener { item.onSettings(appInfo) }
    }

    data class Item(
        val appInfo: AppInfo,
        val onSettings: (AppInfo) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}