package com.cleanerx.app.appcleaner.core

import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.excludeNestedLookups

val AppCleaner.Data?.hasData: Boolean
    get() = this?.junks?.isNotEmpty() ?: false

suspend fun Collection<Exclusion.Path>.excludeNestedLookups(
    matches: Collection<ExpendablesFilter.Match>
): Set<ExpendablesFilter.Match> {
    var temp = matches.map { it.lookup }.toSet()
    this.forEach { temp = it.excludeNestedLookups(temp) }
    return matches
        .filter { temp.contains(it.lookup) }
        .toSet()
}