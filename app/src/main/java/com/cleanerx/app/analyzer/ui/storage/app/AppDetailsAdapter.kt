package com.cleanerx.app.analyzer.ui.storage.app

import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.viewbinding.ViewBinding
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppCodeVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppDataVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppMediaVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsExtraDataVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsHeaderVH
import com.cleanerx.app.common.lists.BindableVH
import com.cleanerx.app.common.lists.differ.AsyncDiffer
import com.cleanerx.app.common.lists.differ.DifferItem
import com.cleanerx.app.common.lists.differ.HasAsyncDiffer
import com.cleanerx.app.common.lists.differ.setupDiffer
import com.cleanerx.app.common.lists.modular.ModularAdapter
import com.cleanerx.app.common.lists.modular.mods.DataBinderMod
import com.cleanerx.app.common.lists.modular.mods.TypedVHCreatorMod
import javax.inject.Inject


class AppDetailsAdapter @Inject constructor() :
    ModularAdapter<AppDetailsAdapter.BaseVH<AppDetailsAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<AppDetailsAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is AppDetailsHeaderVH.Item }) { AppDetailsHeaderVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AppDetailsAppCodeVH.Item }) { AppDetailsAppCodeVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AppDetailsAppDataVH.Item }) { AppDetailsAppDataVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AppDetailsAppMediaVH.Item }) { AppDetailsAppMediaVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is AppDetailsExtraDataVH.Item }) { AppDetailsExtraDataVH(it) })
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