package com.cleanerx.app.appcontrol.ui.list.actions.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.appcontrol.ui.list.actions.AppActionAdapter
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.AppcontrolActionExcludeItemBinding
import com.cleanerx.app.exclusion.core.types.Exclusion


class ExcludeActionVH(parent: ViewGroup) :
    AppActionAdapter.BaseVH<ExcludeActionVH.Item, AppcontrolActionExcludeItemBinding>(
        R.layout.appcontrol_action_exclude_item,
        parent
    ) {

    override val viewBinding = lazy { AppcontrolActionExcludeItemBinding.bind(itemView) }

    override val onBindData: AppcontrolActionExcludeItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        if (item.exclusion == null) {
            icon.setImageResource(R.drawable.ic_shield_24)
            primary.text = getString(R.string.appcontrol_app_exclude_add_title)
            secondary.text = getString(R.string.appcontrol_app_exclude_add_description)
        } else {
            icon.setImageResource(R.drawable.ic_shield_edit_24)
            primary.text = getString(R.string.appcontrol_app_exclude_edit_title)
            secondary.text = getString(R.string.appcontrol_app_exclude_edit_description)
        }
        itemView.setOnClickListener { item.onExclude(item.exclusion) }
    }

    data class Item(
        val appInfo: AppInfo,
        val exclusion: Exclusion.Pkg?,
        val onExclude: (Exclusion.Pkg?) -> Unit,
    ) : AppActionAdapter.Item {

        override val stableId: Long = this::class.java.hashCode().toLong()
    }

}