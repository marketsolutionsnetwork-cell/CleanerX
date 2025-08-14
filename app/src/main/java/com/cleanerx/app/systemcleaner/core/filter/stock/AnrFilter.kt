package com.cleanerx.app.systemcleaner.core.filter.stock

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.R
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.DataAreaManager
import com.cleanerx.app.common.areas.currentAreas
import com.cleanerx.app.common.areas.hasFlags
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaDrawable
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.segs
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.sieve.SegmentCriterium
import com.cleanerx.app.common.sieve.TypeCriterium
import com.cleanerx.app.systemcleaner.core.SystemCleanerSettings
import com.cleanerx.app.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.toDeletion
import com.cleanerx.app.systemcleaner.core.sieve.SystemCrawlerSieve
import javax.inject.Inject
import javax.inject.Provider

class AnrFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val areaManager: DataAreaManager,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override suspend fun getIcon(): CaDrawable = R.drawable.ic_baseline_running_with_errors_24.toCaDrawable()

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_anr_label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_filter_anr_summary.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = setOf(
        DataArea.Type.DATA,
        DataArea.Type.DOWNLOAD_CACHE,
    )

    private var sieve: SystemCrawlerSieve? = null

    override suspend fun initialize() {
        val regexPairs = areaManager.currentAreas()
            .filter { targetAreas().contains(it.type) }
            .filter { it.hasFlags(DataArea.Flag.PRIMARY) }
            .map { area ->
                val path = area.path.child("anr")
                val regex = String.format(
                    "^(?:%s/anr/[\\W\\w]+)$".replace("/", "\\/"),
                    area.path.path.replace("\\", "\\\\")
                )
                path to regex
            }

        if (regexPairs.isNotEmpty()) {
            val config = SystemCrawlerSieve.Config(
                targetTypes = setOf(TypeCriterium.FILE),
                areaTypes = targetAreas(),
                pfpCriteria = setOf(
                    SegmentCriterium(segs("anr"), mode = SegmentCriterium.Mode.Ancestor())
                ),
                pathRegexes = regexPairs.map { Regex(it.second) }.toSet(),
            )
            sieve = sieveFactory.create(config)
            log(TAG) { "initialized() with $config" }
        } else {
            log(TAG, WARN) { "Sieve is underdefined" }
        }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        if (sieve == null) log(TAG, INFO) { "Sieve is underdefined, skipping match" }
        return sieve?.match(item)?.toDeletion()
    }

    override suspend fun process(matches: Collection<SystemCleanerFilter.Match>) {
        matches.deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${hashCode()})"

    @Reusable
    class Factory @Inject constructor(
        private val settings: SystemCleanerSettings,
        private val filterProvider: Provider<AnrFilter>,
        private val rootManager: RootManager,
    ) : SystemCleanerFilter.Factory {

        override suspend fun isEnabled(): Boolean {
            val enabled = settings.filterAnrEnabled.value()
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
        private val TAG = logTag("SystemCleaner", "Filter", "Anr")
    }
}