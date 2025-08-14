package com.cleanerx.app.setup.storage

import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.databinding.SetupStorageItemBinding
import com.cleanerx.app.setup.SetupAdapter


class StorageSetupCardVH(parent: ViewGroup) :
    SetupAdapter.BaseVH<StorageSetupCardVH.Item, SetupStorageItemBinding>(R.layout.setup_storage_item, parent) {

    private val pathAdapter = LocalPathCardAdapter()

    override val viewBinding = lazy {
        SetupStorageItemBinding.bind(itemView).also {
            it.pathItemList.setupDefaults(pathAdapter)
        }
    }

    override val onBindData: SetupStorageItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        item.state.paths.map { pathAccess ->
            LocalPathCardAdapter.Item(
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
        override val state: StorageSetupModule.Result,
        val onPathClicked: (StorageSetupModule.Result.PathAccess) -> Unit,
        val onHelp: () -> Unit,
    ) : SetupAdapter.Item
}