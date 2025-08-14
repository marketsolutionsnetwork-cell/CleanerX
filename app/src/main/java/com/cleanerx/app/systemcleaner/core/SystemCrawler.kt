package com.cleanerx.app.systemcleaner.core

import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.DataAreaManager
import com.cleanerx.app.common.areas.currentAreas
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathGateway
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.Segments
import com.cleanerx.app.common.files.isDirectory
import com.cleanerx.app.common.files.segs
import com.cleanerx.app.common.files.startsWith
import com.cleanerx.app.common.files.walk
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.forensics.FileForensics
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.progress.updateProgressCount
import com.cleanerx.app.common.progress.updateProgressPrimary
import com.cleanerx.app.common.progress.updateProgressSecondary
import com.cleanerx.app.common.sharedresource.useRes
import com.cleanerx.app.exclusion.core.ExclusionManager
import com.cleanerx.app.exclusion.core.pathExclusions
import com.cleanerx.app.exclusion.core.types.match
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.systemcleaner.core.filter.FilterIdentifier
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilterException
import com.cleanerx.app.systemcleaner.core.filter.excludeNestedLookups
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import java.io.IOException
import javax.inject.Inject

class SystemCrawler @Inject constructor(
    private val dispatcherProvider: DispatcherProvider,
    private val areaManager: DataAreaManager,
    private val gatewaySwitch: GatewaySwitch,
    private val exclusionManager: ExclusionManager,
    private val forensics: FileForensics,
) : Progress.Host, Progress.Client {

    private val progressPub = MutableStateFlow<Progress.Data?>(Progress.Data())
    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(250)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    private val matchesInternal = MutableSharedFlow<MatchEvent>(extraBufferCapacity = 1024)
    val matchEvents: Flow<MatchEvent> = matchesInternal

    suspend fun crawl(filters: Set<SystemCleanerFilter>): Collection<FilterContent> {
        log(TAG) { "crawl()" }
        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_searching)
        updateProgressSecondary(com.cleanerx.app.common.R.string.general_progress_generating_searchpaths)
        updateProgressCount(Progress.Count.Indeterminate())

        val exclusions = exclusionManager.pathExclusions(SDMTool.Type.SYSTEMCLEANER)
        log(TAG, INFO) { "Loaded exclusions: $exclusions" }

        val currentAreas = areaManager.currentAreas()
        val targetAreas = filters
            .map { it.targetAreas() }.flatten().toSet()
            .map { type -> currentAreas.filter { it.type == type } }.flatten().toSet()
        log(TAG) { "Target areas wanted by filters: $targetAreas" }

        val globalSkips = mutableSetOf<Segments>()
        if (targetAreas.all { it.path.segments != segs("", "data", "data") }) {
            globalSkips.add(segs("", "data", "data"))
            globalSkips.add(segs("", "data", "user", "0"))
        }
        globalSkips.add(segs("", "data", "media", "0"))
        log(TAG) { "Global skip segments: $globalSkips" }

        val sieveContents = mutableMapOf<FilterIdentifier, Set<SystemCleanerFilter.Match>>()

        listOf(gatewaySwitch, forensics).useRes {
            targetAreas
                .asFlow()
                .flowOn(dispatcherProvider.Default)
                .flatMapMerge(2) { targetArea ->
                    val filter: suspend (APathLookup<*>) -> Boolean = filter@{ toCheck: APathLookup<*> ->
                        if (globalSkips.any { toCheck.segments.startsWith(it) }) {
                            log(TAG, INFO) { "Excluded $toCheck by global skip" }
                            return@filter false
                        }

                        if (toCheck.isDirectory) {
                            val contentAreaCheck = toCheck.child("peek-content-area")
                            val area: DataArea? = forensics.identifyArea(contentAreaCheck)?.dataArea

                            if (area?.type != targetArea.type) {
                                if (Bugs.isTrace) log(TAG, VERBOSE) {
                                    "AreaCheck: Want ${targetArea.type}, Got ${area?.type} for ${toCheck.path}"
                                }
                                return@filter false
                            }
                        }

                        exclusions.none { excl ->
                            excl.match(toCheck).also { if (it) log(TAG, INFO) { "Excluded $toCheck by $excl" } }
                        }
                    }
                    log(TAG) { "Scanning $targetArea" }

                    targetArea.path
                        .walk(
                            gatewaySwitch,
                            options = APathGateway.WalkOptions(onFilter = filter)
                        )
                        .map { targetArea to it }
                        .onCompletion { log(TAG) { "Finished scanning $targetArea" } }
                }
                .buffer(2048 * 4)
                .flatMapMerge(4) { (area, item) ->
                    flow {
                        if (Bugs.isTrace) log(TAG, VERBOSE) { "Trying to match $item" }
                        updateProgressSecondary(item.path)
                        val matched: Pair<SystemCleanerFilter, SystemCleanerFilter.Match>? = filters
                            .filter { it.targetAreas().contains(area.type) }
                            .firstNotNullOfOrNull { filter ->
                                val match = try {
                                    filter.match(item)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: IOException) {
                                    log(TAG, WARN) { "IO error while matching ($filter): ${e.asLog()}" }
                                    null
                                } catch (e: Exception) {
                                    log(TAG, ERROR) { "Sieve failed ($filter): ${e.asLog()}" }
                                    throw SystemCleanerFilterException(filter, e)
                                }
                                if (match != null) filter to match else null
                            }
                        if (matched != null) emit(item to matched)
                    }
                }
                .collect { (item, matched) ->
                    log(TAG, INFO) { "Filter match: $matched <- $item" }
                    sieveContents[matched.first.identifier] =
                        (sieveContents[matched.first.identifier] ?: emptySet()).plus(matched.second)
                    matchesInternal.emit(MatchEvent(matched.first, item))
                }
        }

        val firstPass = sieveContents.map { entry ->
            log(TAG, INFO) { "${entry.key} has ${entry.value.size} matches (first pass)." }
            val filter = filters.single { it.identifier == entry.key }
            FilterContent(
                identifier = entry.key,
                icon = filter.getIcon(),
                label = filter.getLabel(),
                description = filter.getDescription(),
                items = entry.value,
            )
        }

        // With nested exclusions applied

        return firstPass
            .map { it.copy(items = exclusions.excludeNestedLookups(it.items)) }
            .onEach { log(TAG, INFO) { "${it.identifier} has ${it.items.size} matches (second pass)." } }
            .filter { it.items.isNotEmpty() }
    }

    data class MatchEvent(
        val filter: SystemCleanerFilter,
        val match: APathLookup<*>,
    )

    companion object {
        private val TAG = logTag("SystemCleaner", "Crawler")
    }
}