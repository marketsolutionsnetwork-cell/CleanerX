package com.cleanerx.app.setup.storage

import android.content.res.ColorStateList
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.cleanerx.app.R
import com.cleanerx.app.common.getColorForAttr
import com.cleanerx.app.common.lists.BindableVH
import com.cleanerx.app.common.lists.differ.AsyncDiffer
import com.cleanerx.app.common.lists.differ.DifferItem
import com.cleanerx.app.common.lists.differ.HasAsyncDiffer
import com.cleanerx.app.common.lists.differ.setupDiffer
import com.cleanerx.app.common.lists.modular.ModularAdapter
import com.cleanerx.app.common.lists.modular.mods.DataBinderMod
import com.cleanerx.app.common.lists.modular.mods.SimpleVHCreatorMod
import com.cleanerx.app.databinding.SetupSafItemPathBinding
import javax.inject.Inject


class LocalPathCardAdapter @Inject constructor() :
    ModularAdapter<LocalPathCardAdapter.VH>(),
    HasAsyncDiffer<LocalPathCardAdapter.Item> {

    override val asyncDiffer: AsyncDiffer<*, Item> = setupDiffer()

    override fun getItemCount(): Int = data.size

    init {
        addMod(DataBinderMod(data))
        addMod(SimpleVHCreatorMod { VH(it) })
    }

    data class Item(
        val pathAccess: StorageSetupModule.Result.PathAccess,
        val onClicked: (StorageSetupModule.Result.PathAccess) -> Unit,
    ) : DifferItem {
        override val stableId: Long = this.javaClass.hashCode().toLong()
    }

    class VH(parent: ViewGroup) :
        ModularAdapter.VH(R.layout.setup_storage_path_item, parent),
        BindableVH<Item, SetupSafItemPathBinding> {

        override val viewBinding = lazy { SetupSafItemPathBinding.bind(itemView) }

        override val onBindData: SetupSafItemPathBinding.(
            item: Item,
            payloads: List<Any>
        ) -> Unit = { item, _ ->
            icon.apply {
                setImageResource(
                    if (item.pathAccess.hasAccess) R.drawable.folder_lock_open else R.drawable.folder_lock
                )
                imageTintList = if (item.pathAccess.hasAccess) {
                    ColorStateList.valueOf(context.getColorForAttr(androidx.appcompat.R.attr.colorPrimary))
                } else {
                    ColorStateList.valueOf(context.getColorForAttr(androidx.appcompat.R.attr.colorControlNormal))
                }
            }

            primary.text = item.pathAccess.label.get(context)
            secondary.text = item.pathAccess.localPath.userReadablePath.get(context)
            tertiary.isVisible = item.pathAccess.hasAccess
            itemView.setOnClickListener { item.onClicked(item.pathAccess) }
        }

    }
}