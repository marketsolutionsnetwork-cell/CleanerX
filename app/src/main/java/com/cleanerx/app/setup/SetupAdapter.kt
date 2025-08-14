package com.cleanerx.app.setup

import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.viewbinding.ViewBinding
import com.cleanerx.app.common.lists.BindableVH
import com.cleanerx.app.common.lists.differ.AsyncDiffer
import com.cleanerx.app.common.lists.differ.DifferItem
import com.cleanerx.app.common.lists.differ.HasAsyncDiffer
import com.cleanerx.app.common.lists.differ.setupDiffer
import com.cleanerx.app.common.lists.modular.ModularAdapter
import com.cleanerx.app.common.lists.modular.mods.DataBinderMod
import com.cleanerx.app.common.lists.modular.mods.TypedVHCreatorMod
import com.cleanerx.app.setup.automation.AutomationSetupCardVH
import com.cleanerx.app.setup.inventory.InventorySetupCardVH
import com.cleanerx.app.setup.notification.NotificationSetupCardVH
import com.cleanerx.app.setup.root.RootSetupCardVH
import com.cleanerx.app.setup.saf.SAFSetupCardVH
import com.cleanerx.app.setup.shizuku.ShizukuSetupCardVH
import com.cleanerx.app.setup.storage.StorageSetupCardVH
import com.cleanerx.app.setup.usagestats.UsageStatsSetupCardVH
import javax.inject.Inject


class
SetupAdapter @Inject constructor() :
    ModularAdapter<SetupAdapter.BaseVH<SetupAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<SetupAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is StorageSetupCardVH.Item }) { StorageSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is UsageStatsSetupCardVH.Item }) { UsageStatsSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is SAFSetupCardVH.Item }) { SAFSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AutomationSetupCardVH.Item }) { AutomationSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is RootSetupCardVH.Item }) { RootSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is NotificationSetupCardVH.Item }) { NotificationSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is ShizukuSetupCardVH.Item }) { ShizukuSetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is InventorySetupCardVH.Item }) { InventorySetupCardVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is SetupModuleLoadingCardVH.Item }) { SetupModuleLoadingCardVH(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(
        @LayoutRes layoutId: Int,
        parent: ViewGroup
    ) : VH(layoutId, parent), BindableVH<D, B>

    interface Item : DifferItem {

        val state: SetupModule.State

        override val stableId: Long
            get() = state.type.name.hashCode().toLong()

        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new ->
                if (new::class.isInstance(old)) new else null
            }
    }
}