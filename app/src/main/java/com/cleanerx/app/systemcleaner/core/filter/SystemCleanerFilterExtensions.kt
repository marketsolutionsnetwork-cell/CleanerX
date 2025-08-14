package com.cleanerx.app.systemcleaner.core.filter

import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.excludeNestedLookups
import com.cleanerx.app.systemcleaner.core.sieve.SystemCrawlerSieve

suspend fun SystemCrawlerSieve.Result.toDeletion(): SystemCleanerFilter.Match.Deletion? {
    return if (matches) SystemCleanerFilter.Match.Deletion(item) else null
}

suspend fun Collection<Exclusion.Path>.excludeNestedLookups(
    matches: Collection<SystemCleanerFilter.Match>
): Set<SystemCleanerFilter.Match> {
    var temp = matches.map { it.lookup }.toSet()
    this.forEach { temp = it.excludeNestedLookups(temp) }
    return matches
        .filter { temp.contains(it.lookup) }
        .toSet()
}