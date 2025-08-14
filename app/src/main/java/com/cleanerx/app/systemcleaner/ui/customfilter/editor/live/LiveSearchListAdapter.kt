package com.cleanerx.app.systemcleaner.ui.customfilter.editor.live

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
import javax.inject.Inject


class LiveSearchListAdapter @Inject constructor() :
    ModularAdapter<LiveSearchListAdapter.BaseVH<LiveSearchListAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<LiveSearchListAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is LiveSearchListRow.Item }) { LiveSearchListRow(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(@LayoutRes layoutId: Int, parent: ViewGroup) :
        VH(layoutId, parent), BindableVH<D, B>

    interface Item : DifferItem {
        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new -> if (new::class.isInstance(old)) new else null }
    }
}