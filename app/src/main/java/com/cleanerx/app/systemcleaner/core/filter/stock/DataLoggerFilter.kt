package com.cleanerx.app.systemcleaner.core.filter.stock

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaDrawable
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.segs
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.sieve.SegmentCriterium
import com.cleanerx.app.common.sieve.SegmentCriterium.Mode
import com.cleanerx.app.common.sieve.TypeCriterium
import com.cleanerx.app.systemcleaner.core.SystemCleanerSettings
import com.cleanerx.app.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.toDeletion
import com.cleanerx.app.systemcleaner.core.sieve.SystemCrawlerSieve
import javax.inject.Inject
import javax.inject.Provider

class DataLoggerFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override suspend fun getIcon(): CaDrawable = R.drawable.ic_baseline_format_list_bulleted_24.toCaDrawable()

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_datalogger_label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_filter_datalogger_summary.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = setOf(
        DataArea.Type.DATA,
    )

    private lateinit var sieve: SystemCrawlerSieve

    override suspend fun initialize() {
        val config = SystemCrawlerSieve.Config(
            areaTypes = targetAreas(),
            targetTypes = setOf(TypeCriterium.FILE),
            pfpCriteria = setOf(
                SegmentCriterium(segs("logger"), mode = Mode.Ancestor()),
                SegmentCriterium(segs("log"), mode = Mode.Ancestor()),
                SegmentCriterium(segs("log_other_mode"), mode = Mode.Ancestor()),
            ),
        )

        sieve = sieveFactory.create(config)
        log(TAG) { "initialized() with $config" }
    }


    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        return sieve.match(item).toDeletion()
    }

    override suspend fun process(matches: Collection<SystemCleanerFilter.Match>) {
        matches.deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${hashCode()})"

    @Reusable
    class Factory @Inject constructor(
        private val settings: SystemCleanerSettings,
        private val filterProvider: Provider<DataLoggerFilter>,
        private val rootManager: RootManager,
    ) : SystemCleanerFilter.Factory {

        override suspend fun isEnabled(): Boolean {
            val enabled = settings.filterDataLoggerEnabled.value()
            val useRoot = rootManager.canUseRootNow()
            if (enabled && !useRoot) log(TAG, INFO) { "Filter is enabled, but requires root, which is unavailable." }
            return enabled && useRoot
        }

        override suspend fun create(): SystemCleanerFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): SystemCleanerFilter.Factory
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "DataLogger")
    }
}