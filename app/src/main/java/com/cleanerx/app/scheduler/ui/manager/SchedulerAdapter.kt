package com.cleanerx.app.scheduler.ui.manager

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
import com.cleanerx.app.scheduler.ui.manager.items.AlarmHintRowVH
import com.cleanerx.app.scheduler.ui.manager.items.BatteryHintRowVH
import com.cleanerx.app.scheduler.ui.manager.items.ScheduleRowVH
import javax.inject.Inject


class SchedulerAdapter @Inject constructor() :
    ModularAdapter<SchedulerAdapter.BaseVH<SchedulerAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<SchedulerAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is ScheduleRowVH.Item }) { ScheduleRowVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AlarmHintRowVH.Item }) { AlarmHintRowVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is BatteryHintRowVH.Item }) { BatteryHintRowVH(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(
        @LayoutRes layoutId: Int,
        parent: ViewGroup
    ) : VH(layoutId, parent), BindableVH<D, B>

    interface Item : DifferItem {
        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new ->
                if (new::class.isInstance(old)) new else null
            }
    }
}