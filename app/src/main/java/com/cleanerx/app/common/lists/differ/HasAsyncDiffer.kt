package com.cleanerx.app.common.lists.differ

import com.cleanerx.app.common.lists.DataAdapter

interface HasAsyncDiffer<T : DifferItem> : DataAdapter<T> {

    override val data: List<T>
        get() = asyncDiffer.currentList

    val asyncDiffer: AsyncDiffer<*, T>

}