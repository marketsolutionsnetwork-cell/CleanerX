package com.cleanerx.app.main.ui.areas

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.label
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.DataAreasListItemBinding


class DataAreaRowVH(parent: ViewGroup) :
    DataAreasAdapter.BaseVH<DataAreaRowVH.Item, DataAreasListItemBinding>(
        R.layout.data_areas_list_item,
        parent
    ) {

    override val viewBinding = lazy { DataAreasListItemBinding.bind(itemView) }

    override val onBindData: DataAreasListItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->
        val area = item.area
        icon.setImageResource(R.drawable.ic_sd_storage)
        primary.text = area.type.label.get(context)
        secondary.text = area.path.userReadablePath.get(context)
    }

    data class Item(
        val area: DataArea,
    ) : DataAreasAdapter.Item {

        override val stableId: Long = area.path.hashCode().toLong()
    }

}