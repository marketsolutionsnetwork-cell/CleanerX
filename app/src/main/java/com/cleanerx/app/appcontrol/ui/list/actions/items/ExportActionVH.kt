package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionBackupItemBinding


class ExportActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<ExportActionVH.Item, AppcontrolActionBackupItemBinding>(
        R.layout.appcontrol_action_backup_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionBackupItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionBackupItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val appInfo = item.appInfo

        itemView.setOnClickListener { item.onBackup(appInfo) }
    }

    data class Item(
        val appInfo: AppInfo,
        val onBackup: (AppInfo) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}