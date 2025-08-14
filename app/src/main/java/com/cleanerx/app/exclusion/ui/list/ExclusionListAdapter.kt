package com.cleanerx.app.exclusion.ui.list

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
import com.cleanerx.app.common.lists.selection.SelectableVH
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.ui.list.types.PackageExclusionVH
import com.cleanerx.app.exclusion.ui.list.types.PathExclusionVH
import com.cleanerx.app.exclusion.ui.list.types.SegmentExclusionVH
import javax.inject.Inject


class ExclusionListAdapter @Inject constructor() :
    ModularAdapter<ExclusionListAdapter.BaseVH<ExclusionListAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<ExclusionListAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is PackageExclusionVH.Item }) { PackageExclusionVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is PathExclusionVH.Item }) { PathExclusionVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is SegmentExclusionVH.Item }) { SegmentExclusionVH(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(
        @LayoutRes layoutId: Int,
        parent: ViewGroup
    ) : VH(layoutId, parent), BindableVH<D, B>, SelectableVH

    interface Item : DifferItem, SelectableItem {

        val exclusion: Exclusion
        val isDefault: Boolean

        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new ->
                if (new::class.isInstance(old)) new else null
            }
    }
}