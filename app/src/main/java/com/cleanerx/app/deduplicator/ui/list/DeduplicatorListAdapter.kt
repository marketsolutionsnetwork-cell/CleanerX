package com.cleanerx.app.deduplicator.ui.list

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
import com.cleanerx.app.common.lists.selection.SelectableItem
import com.cleanerx.app.deduplicator.core.Duplicate
import javax.inject.Inject


class DeduplicatorListAdapter @Inject constructor() :
    ModularAdapter<DeduplicatorListAdapter.BaseVH<DeduplicatorListAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<DeduplicatorListAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is DeduplicatorListGridVH.Item }) { DeduplicatorListGridVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is DeduplicatorListLinearVH.Item }) { DeduplicatorListLinearVH(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(
        @LayoutRes layoutId: Int,
        parent: ViewGroup
    ) : VH(layoutId, parent), BindableVH<D, B>

    interface Item : DifferItem, SelectableItem {

        val cluster: Duplicate.Cluster

        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new ->
                if (new::class.isInstance(old)) new else null
            }
    }
}