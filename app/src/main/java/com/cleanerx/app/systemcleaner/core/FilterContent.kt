package com.cleanerx.app.systemcleaner.core

import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.systemcleaner.core.filter.FilterIdentifier
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter

data class FilterContent(
    val identifier: FilterIdentifier,
    val icon: CaDrawable,
    val label: CaString,
    val description: CaString,
    val items: Collection<SystemCleanerFilter.Match>
) {
    val size: Long
        get() = items.sumOf { it.lookup.size }
}