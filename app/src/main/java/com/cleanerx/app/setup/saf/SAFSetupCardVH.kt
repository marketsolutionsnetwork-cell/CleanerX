package com.cleanerx.app.setup.saf

import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.databinding.SetupSafItemBinding
import com.cleanerx.app.setup.SetupAdapter


class SAFSetupCardVH(parent: ViewGroup) :
    SetupAdapter.BaseVH<SAFSetupCardVH.Item, SetupSafItemBinding>(R.layout.setup_saf_item, parent) {

    private val pathAdapter = SAFCardPathAdapter()

    override val viewBinding = lazy {
        SetupSafItemBinding.bind(itemView).also {
            it.safItemList.setupDefaults(pathAdapter)
        }
    }

    override val onBindData: SetupSafItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        item.state.paths.map { pathAccess ->
            SAFCardPathAdapter.Item(
                pathAccess,
                onClicked = { item.onPathClicked(pathAccess) }
            )
        }.run { pathAdapter.update(this) }

        grantAction.apply {
            isGone = item.state.isComplete
            setOnClickListener {
                item.state.paths
                    .firstOrNull { !it.hasAccess }
                    ?.let { item.onPathClicked(it) }
            }
        }

        helpAction.setOnClickListener { item.onHelp() }
    }

    data class Item(
        override val state: SAFSetupModule.Result,
        val onPathClicked: (SAFSetupModule.Result.PathAccess) -> Unit,
        val onHelp: () -> Unit,
    ) : SetupAdapter.Item
}