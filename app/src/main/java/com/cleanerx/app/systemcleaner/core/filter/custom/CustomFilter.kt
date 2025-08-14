package com.cleanerx.app.systemcleaner.core.filter.custom

import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaDrawable
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.FileType
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.sieve.TypeCriterium
import com.cleanerx.app.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.FilterIdentifier
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.sieve.SystemCrawlerSieve

class CustomFilter @AssistedInject constructor(
    @Assisted private val filterConfig: CustomFilterConfig,
    private val systemCrawlerSieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override val identifier: FilterIdentifier = filterConfig.identifier

    override suspend fun getIcon(): CaDrawable = R.drawable.air_filter.toCaDrawable()

    override suspend fun getLabel(): CaString = filterConfig.label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_customfilter_label.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = filterConfig.areas ?: DataArea.Type.entries.toSet()

    private lateinit var sieve: SystemCrawlerSieve

    override suspend fun initialize() {
        val sieveConfig = SystemCrawlerSieve.Config(
            areaTypes = targetAreas(),
            targetTypes = filterConfig.fileTypes?.map {
                when (it) {
                    FileType.DIRECTORY -> TypeCriterium.DIRECTORY
                    FileType.SYMBOLIC_LINK -> TypeCriterium.FILE
                    FileType.FILE -> TypeCriterium.FILE
                    FileType.UNKNOWN -> TypeCriterium.FILE
                }
            }?.toSet(),
            pathCriteria = filterConfig.pathCriteria,
            nameCriteria = filterConfig.nameCriteria,
            pathExclusions = filterConfig.exclusionCriteria,
            minimumSize = filterConfig.sizeMinimum,
            maximumSize = filterConfig.sizeMaximum,
            minimumAge = filterConfig.ageMinimum,
            maximumAge = filterConfig.ageMaximum,
            pathRegexes = filterConfig.pathRegexes,
        )
        sieve = systemCrawlerSieveFactory.create(sieveConfig)
        log(TAG) { "initialized()" }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        if (!sieve.match(item).matches) return null

        return SystemCleanerFilter.Match.Deletion(item)
    }

    override suspend fun process(matches: Collection<SystemCleanerFilter.Match>) {
        matches.deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${filterConfig.label})"

    @AssistedFactory
    interface Factory {
        fun create(filterConfig: CustomFilterConfig): CustomFilter
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "Custom")
    }
}
