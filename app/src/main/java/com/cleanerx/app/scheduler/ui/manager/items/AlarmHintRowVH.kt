package com.cleanerx.app.scheduler.ui.manager.items

import android.view.ViewGroup
import com.cleanerx.app.R
import com.cleanerx.app.common.lists.binding
import com.cleanerx.app.databinding.SchedulerManagerListAlarmhintItemBinding
import com.cleanerx.app.scheduler.core.SchedulerManager
import com.cleanerx.app.scheduler.ui.manager.SchedulerAdapter


class AlarmHintRowVH(parent: ViewGroup) :
    SchedulerAdapter.BaseVH<AlarmHintRowVH.Item, SchedulerManagerListAlarmhintItemBinding>(
        R.layout.scheduler_manager_list_alarmhint_item,
        parent
    ) {

    override val viewBinding = lazy { SchedulerManagerListAlarmhintItemBinding.bind(itemView) }

    override val onBindData: SchedulerManagerListAlarmhintItemBinding.(
        item: Item,
        payloads: List<Any>
    ) -> Unit = binding { item ->

    }

    data class Item(
        val state: SchedulerManager.State,
    ) : SchedulerAdapter.Item {

        override val stableId: Long = Item::class.java.hashCode().toLong()
    }
}