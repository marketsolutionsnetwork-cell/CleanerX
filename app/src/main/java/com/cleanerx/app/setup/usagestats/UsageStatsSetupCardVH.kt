package com.cleanerx.app.setup.usagestats

import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.SetupUsagestatsItemBinding
import com.cleanerx.app.setup.SetupAdapter


class UsageStatsSetupCardVH(parent: ViewGroup) :
    SetupAdapter.BaseVH<UsageStatsSetupCardVH.Item, SetupUsagestatsItemBinding>(
        R.layout.setup_usagestats_item,
        parent
    ) {


    override val viewBinding = lazy { SetupUsagestatsItemBinding.bind(itemView) }

    override val onBindData: SetupUsagestatsItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        grantState.isGone = item.state.missingPermission.isNotEmpty()

        grantAction.apply {
            isGone = item.state.isComplete
            setOnClickListener { item.onGrantAction() }
        }
        helpAction.setOnClickListener { item.onHelp() }
    }

    data class Item(
        override val state: UsageStatsSetupModule.Result,
        val onGrantAction: () -> Unit,
        val onHelp: () -> Unit,
    ) : SetupAdapter.Item
}