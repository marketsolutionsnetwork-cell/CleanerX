package com.cleanerx.app.deduplicator.ui.details.cluster

import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.viewbinding.ViewBinding
import com.cleanerx.app.common.files.APath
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
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ChecksumGroupFileVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ChecksumGroupHeaderVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ClusterHeaderVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.PHashGroupFileVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.PHashGroupHeaderVH
import javax.inject.Inject


class ClusterAdapter @Inject constructor() :
    ModularAdapter<ClusterAdapter.BaseVH<ClusterAdapter.Item, ViewBinding>>(),
    HasAsyncDiffer<ClusterAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(TypedVHCreatorMod({ data[it] is ClusterHeaderVH.Item }) { ClusterHeaderVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is ChecksumGroupHeaderVH.Item }) { ChecksumGroupHeaderVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is ChecksumGroupFileVH.Item }) { ChecksumGroupFileVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is PHashGroupHeaderVH.Item }) { PHashGroupHeaderVH(it) })
        addMod(TypedVHCreatorMod({ data[it] is PHashGroupFileVH.Item }) { PHashGroupFileVH(it) })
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

    interface ClusterItem : Item {
        val cluster: Duplicate.Cluster
        val identifier: Duplicate.Cluster.Id
            get() = cluster.identifier

        interface VH
    }

    interface GroupItem : Item {
        val group: Duplicate.Group
        val identifier: Duplicate.Group.Id
            get() = group.identifier

        interface VH
    }

    interface DuplicateItem : Item {
        val duplicate: Duplicate
        val identifier: Duplicate.Id
            get() = duplicate.identifier
        val path: APath
            get() = duplicate.path

        interface VH
    }
}