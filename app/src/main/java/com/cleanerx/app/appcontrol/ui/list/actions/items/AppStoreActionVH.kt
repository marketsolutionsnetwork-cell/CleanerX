package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionAppstoreItemBinding


class AppStoreActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<AppStoreActionVH.Item, AppcontrolActionAppstoreItemBinding>(
        R.layout.appcontrol_action_appstore_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionAppstoreItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionAppstoreItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appInfo = item.appInfo

        itemView.setOnClickListener { item.onAppStore(appInfo) }
    }

    data class Item(
        val appInfo: AppInfo,
        val onAppStore: (AppInfo) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}