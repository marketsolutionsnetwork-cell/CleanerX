package com.cleanerx.app.corpsefinder.ui.details.corpse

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
import com.cleanerx.app.corpsefinder.ui.details.corpse.elements.CorpseElementFileVH
import com.cleanerx.app.corpsefinder.ui.details.corpse.elements.CorpseElementHeaderVH
import javax.inject.Inject


class CorpseElementsAdapter @Inject constructor() :
    ModularAdapter<CorpseElementsAdapter.BaseVH<CorpseElementsAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<CorpseElementsAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is CorpseElementHeaderVH.Item }) { CorpseElementHeaderVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is CorpseElementFileVH.Item }) { CorpseElementFileVH(it) })
    }

    abstract class BaseVH<D : Item, B : ViewBinding>(
        @LayoutRes layoutId: Int,
        parent: ViewGroup
    ) : VH(layoutId, parent), BindableVH<D, B>

    interface Item : DifferItem, SelectableItem {
        override val payloadProvider: ((DifferItem, DifferItem) -> DifferItem?)
            get() = { old, new ->
                if (new::class.isInstance(old)) new else null
            }
    }
}