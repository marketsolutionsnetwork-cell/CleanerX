package com.cleanerx.app.common.picker

import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.files.APathLookup

data class PickerItem(
    val lookup: APathLookup<*>,
    val parent: PickerItem?,
    val dataArea: DataArea,
    val selected: Boolean,
    val selectable: Boolean,
)