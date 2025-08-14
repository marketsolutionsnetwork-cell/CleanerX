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
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.segs
import com.cleanerx.app.common.files.toSegs
import com.cleanerx.app.common.sieve.NameCriterium
import com.cleanerx.app.common.sieve.SegmentCriterium
import com.cleanerx.app.common.sieve.TypeCriterium
import com.cleanerx.app.systemcleaner.core.SystemCleanerSettings
import com.cleanerx.app.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.sieve.SystemCrawlerSieve
import java.time.Duration
import javax.inject.Inject
import javax.inject.Provider

@Reusable
class LogFilesFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override suspend fun getIcon(): CaDrawable = R.drawable.ic_baseline_format_list_bulleted_24.toCaDrawable()

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_logfiles_label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_filter_logfiles_summary.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = sieves.map { it.config.areaTypes!! }.flatten().toSet()

    private lateinit var sieves: List<SystemCrawlerSieve>

    override suspend fun initialize() {
        val toLoad = mutableListOf<SystemCrawlerSieve.Config>()

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.SDCARD),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium(".log", mode = NameCriterium.Mode.End())),
            pathExclusions = setOf(
                SegmentCriterium(segs(".indexeddb.leveldb"), mode = SegmentCriterium.Mode.Contain(allowPartial = true)),
                SegmentCriterium(segs("t", "Paths"), mode = SegmentCriterium.Mode.Contain()),
                SegmentCriterium(segs("app_chrome"), mode = SegmentCriterium.Mode.Contain()),
                SegmentCriterium(segs("app_webview"), mode = SegmentCriterium.Mode.Contain()),
                SegmentCriterium(segs("leveldb"), mode = SegmentCriterium.Mode.Contain()),
                SegmentCriterium(segs("shared_proto_db"), mode = SegmentCriterium.Mode.Contain()),
            ),
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DOWNLOAD_CACHE),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium(".log", mode = NameCriterium.Mode.End())),
        ).run { toLoad.add(this) }


        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA_VENDOR),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium(".txt.old", mode = NameCriterium.Mode.End())),
            pfpCriteria = setOf(
                SegmentCriterium("radio/extended_logs".toSegs(), mode = SegmentCriterium.Mode.Ancestor())
            )
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA_VENDOR),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium("bt_activity_pkt.txt.last", mode = NameCriterium.Mode.Equal())),
            pfpCriteria = setOf(SegmentCriterium("bluetooth".toSegs(), mode = SegmentCriterium.Mode.Ancestor()))
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA_SYSTEM),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium("checkpoints-", mode = NameCriterium.Mode.Start())),
            pfpCriteria = setOf(SegmentCriterium(segs("shutdown-checkpoints"), mode = SegmentCriterium.Mode.Ancestor()))
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA_MISC),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium("update_engine.", mode = NameCriterium.Mode.Start())),
            pfpCriteria = setOf(
                SegmentCriterium("update_engine_log".toSegs(), mode = SegmentCriterium.Mode.Ancestor())
            ),
            minimumAge = Duration.ofDays(2),
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA_MISC),
            targetTypes = setOf(TypeCriterium.FILE),
            nameCriteria = setOf(NameCriterium("last_kmsg.", mode = NameCriterium.Mode.Start())),
            pfpCriteria = setOf(
                SegmentCriterium("recovery".toSegs(), mode = SegmentCriterium.Mode.Ancestor())
            ),
        ).run { toLoad.add(this) }

        SystemCrawlerSieve.Config(
            areaTypes = setOf(DataArea.Type.DATA),
            targetTypes = setOf(TypeCriterium.FILE, TypeCriterium.DIRECTORY),
            pfpCriteria = setOf(
                SegmentCriterium("miuilog/stability/scout/app".toSegs(), mode = SegmentCriterium.Mode.Ancestor())
            ),
        ).run { toLoad.add(this) }

        log(TAG) { "initialized() with $toLoad" }
        sieves = toLoad.map { sieveFactory.create(it) }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        val match = sieves.firstOrNull { it.match(item).matches }
        if (match == null) return null

        return SystemCleanerFilter.Match.Deletion(item)
    }

    override suspend fun process(matches: Collection<SystemCleanerFilter.Match>) {
        matches.deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${hashCode()})"

    @Reusable
    class Factory @Inject constructor(
        private val settings: SystemCleanerSettings,
        private val filterProvider: Provider<LogFilesFilter>
    ) : SystemCleanerFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterLogFilesEnabled.value()
        override suspend fun create(): SystemCleanerFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): SystemCleanerFilter.Factory
    }

    companion object {
        private val EDGECASE_TELEGRAMX by lazy { Regex(".+/pmc/db/\\d+\\.log") }
        private val TAG = logTag("SystemCleaner", "Filter", "LogFiles")
    }
}