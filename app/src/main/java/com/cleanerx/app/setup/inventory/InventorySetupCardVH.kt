package com.cleanerx.app.setup.inventory

import android.view.ViewGroup
import androidx.core.view.isGone
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.common.ui.setLeftIcon
import com.cleanerx.app.databinding.SetupInventoryItemBinding
import com.cleanerx.app.setup.SetupAdapter


class InventorySetupCardVH(parent: ViewGroup) :
    SetupAdapter.BaseVH<InventorySetupCardVH.Item, SetupInventoryItemBinding>(
        R.layout.setup_inventory_item,
        parent
    ) {

    override val viewBinding = lazy { SetupInventoryItemBinding.bind(itemView) }

    override val onBindData: SetupInventoryItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val state = item.state

        grantState.apply {
            setTextColor(
                getColorForAttr(
                    when {
                        state.isAccessFaked -> androidx.appcompat.R.attr.colorError
                        else -> androidx.appcompat.R.attr.colorPrimary
                    }
                )
            )
            text = when {
                state.isAccessFaked -> getString(R.string.setup_permission_error_label)
                else -> getString(R.string.setup_permission_granted_label)
            }

            when {
                state.isAccessFaked -> setLeftIcon(
                    R.drawable.ic_error_onsurface,
                    androidx.appcompat.R.attr.colorError
                )

                else -> setLeftIcon(
                    R.drawable.ic_check_circle,
                    androidx.appcompat.R.attr.colorPrimary
                )
            }

            isGone = item.state.missingPermission.isNotEmpty()
        }

        grantHint.apply {
            text = getString(R.string.setup_inventory_invalid_message)
            isGone = !state.isAccessFaked
        }

        grantAction.apply {
            text = when {
                state.isAccessFaked -> getString(com.cleanerx.app.common.R.string.general_open_system_settings_action)
                else -> getString(com.cleanerx.app.common.R.string.general_grant_access_action)
            }
            isGone = item.state.isComplete
            setOnClickListener { item.onGrantAction() }
        }

        helpAction.setOnClickListener { item.onHelp() }
    }

    data class Item(
        override val state: InventorySetupModule.Result,
        val onGrantAction: () -> Unit,
        val onHelp: () -> Unit,
    ) : SetupAdapter.Item
}