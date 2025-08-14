package com.cleanerx.app.systemcleaner.core

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.PathException
import com.cleanerx.app.common.files.isAncestorOf
import com.cleanerx.app.common.files.matches
import com.cleanerx.app.common.flow.replayingShare
import com.cleanerx.app.common.forensics.FileForensics
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.progress.updateProgressPrimary
import com.cleanerx.app.common.progress.updateProgressSecondary
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.sharedresource.SharedResource
import com.cleanerx.app.common.sharedresource.keepResourceHoldersAlive
import com.cleanerx.app.exclusion.core.ExclusionManager
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.PathExclusion
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.systemcleaner.core.filter.FilterIdentifier
import com.cleanerx.app.systemcleaner.core.filter.FilterSource
import com.cleanerx.app.systemcleaner.core.filter.SystemCleanerFilter
import com.cleanerx.app.systemcleaner.core.filter.excludeNestedLookups
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerOneClickTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerProcessingTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerScanTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerSchedulerTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class SystemCleaner @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    private val fileForensics: FileForensics,
    private val gatewaySwitch: GatewaySwitch,
    private val crawler: SystemCrawler,
    private val exclusionManager: ExclusionManager,
    private val filterSourceProvider: Provider<FilterSource>,
    private val pkgOps: PkgOps,
    rootManager: RootManager,
) : SDMTool, Progress.Client {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope)

    private val progressPub = MutableStateFlow<Progress.Data?>(null)
    override val progress: Flow<Progress.Data?> = progressPub
    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    private val internalData = MutableStateFlow(null as Data?)

    override val type: SDMTool.Type = SDMTool.Type.SYSTEMCLEANER

    override val state: Flow<State> = combine(
        internalData,
        progress,
        rootManager.useRoot,
    ) { data, progress, useRoot ->
        State(
            data = data,
            progress = progress,
            areSystemFilterAvailable = useRoot,
        )
    }.replayingShare(appScope)

    private val toolLock = Mutex()
    override suspend fun submit(task: SDMTool.Task): SDMTool.Task.Result = toolLock.withLock {
        task as SystemCleanerTask
        log(TAG) { "submit($task) starting..." }
        updateProgress { Progress.Data() }

        try {
            val result = keepResourceHoldersAlive(fileForensics, gatewaySwitch, pkgOps) {
                when (task) {
                    is SystemCleanerScanTask -> performScan(task)
                    is SystemCleanerProcessingTask -> performProcessing(task)
                    is SystemCleanerSchedulerTask -> {
                        performScan()
                        performProcessing().let {
                            SystemCleanerSchedulerTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths
                            )
                        }
                    }

                    is SystemCleanerOneClickTask -> {
                        performScan()
                        performProcessing().let {
                            SystemCleanerOneClickTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths
                            )
                        }
                    }
                }
            }
            log(TAG, INFO) { "submit($task) finished: $result" }
            result
        } finally {
            updateProgress { null }
        }
    }

    private suspend fun performScan(
        task: SystemCleanerScanTask = SystemCleanerScanTask()
    ): SystemCleanerScanTask.Success {
        log(TAG, VERBOSE) { "performScan(): $task" }
        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_searching)

        internalData.value = null
        val filterSource = filterSourceProvider.get()
        val results = crawler.withProgress(this) {
            crawl(filterSource.create(onlyEnabled = true))
        }

        log(TAG) { "Warming up fields..." }
        results.forEach { it.size }
        log(TAG) { "Field warm up done." }

        internalData.value = Data(
            filterContents = results
        )

        return SystemCleanerScanTask.Success(
            itemCount = results.sumOf { it.items.size },
            recoverableSpace = results.sumOf { it.size },
        )
    }

    private suspend fun performProcessing(
        task: SystemCleanerProcessingTask = SystemCleanerProcessingTask()
    ): SystemCleanerProcessingTask.Success {
        log(TAG, VERBOSE) { "performProcessing(): $task" }

        val snapshot = internalData.value ?: throw IllegalStateException("Data is null")

        val processedContents = mutableMapOf<FilterContent, Set<SystemCleanerFilter.Match>>()

        val targetFilters = task.targetFilters ?: snapshot.filterContents.map { it.identifier }
        val filterSource = filterSourceProvider.get()
        val filters = filterSource.create(onlyEnabled = false)

        targetFilters.forEach { targetIdentifier ->
            val filterContent = snapshot.filterContents.single { it.identifier == targetIdentifier }
            updateProgressPrimary(caString { filterContent.label.get(it) })

            val filter = filters.singleOrNull { it.identifier == targetIdentifier }
                ?: throw IllegalStateException("No filter matches $targetIdentifier")

            val processed = mutableSetOf<SystemCleanerFilter.Match>()
            val targetMatches = filterContent.items.filter {
                task.targetContent == null || task.targetContent.contains(it.path)
            }

            filter.withProgress(
                client = this,
                onUpdate = { old, new ->
                    old?.copy(
                        secondary = new?.primary ?: CaString.EMPTY,
                        count = new?.count ?: Progress.Data().count,
                    )
                },
            ) {
                try {
                    process(targetMatches)
                    log(TAG) { "Processed ${targetMatches.size} for ${filter.identifier}!" }
                    processed.addAll(targetMatches)
                } catch (e: PathException) {
                    log(TAG, ERROR) { "Failed to process for ${filter.identifier}: ${e.asLog()}" }
                }
            }

            processedContents[filterContent] = processed
        }

        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_loading)
        updateProgressSecondary(CaString.EMPTY)

        var gainedContentSize = 0L
        val processedContent = mutableSetOf<APath>()

        internalData.value = snapshot.copy(
            filterContents = snapshot.filterContents
                .map { filterContent ->
                    when {
                        processedContents.containsKey(filterContent) -> filterContent.copy(
                            items = filterContent.items.filter { contentItem ->
                                val isProcessed = processedContents[filterContent]!!.any { processed ->
                                    processed.path.isAncestorOf(contentItem.path) || processed.path.matches(contentItem.path)
                                }
                                if (isProcessed) {
                                    gainedContentSize += contentItem.expectedGain
                                    processedContent.add(contentItem.path)
                                }
                                !isProcessed
                            }
                        )

                        else -> filterContent
                    }
                }
                .filter { it.items.isNotEmpty() }
        )

        return SystemCleanerProcessingTask.Success(
            affectedSpace = gainedContentSize,
            affectedPaths = processedContent,
        )
    }

    suspend fun exclude(identifier: FilterIdentifier, exclusionTargets: Set<APath>) = toolLock.withLock {
        log(TAG) { "exclude(): $identifier, ${exclusionTargets.size}" }
        val exclusions = exclusionTargets.map {
            PathExclusion(
                path = it,
                tags = setOf(Exclusion.Tag.SYSTEMCLEANER),
            )
        }.toSet()
        exclusionManager.save(exclusions)

        val snapshot = internalData.value!!
        internalData.value = snapshot.copy(
            filterContents = snapshot.filterContents
                .map { it.copy(items = exclusions.excludeNestedLookups(it.items)) }
                .filter { it.items.isNotEmpty() }
        )
    }

    data class State(
        val data: Data?,
        val progress: Progress.Data?,
        val areSystemFilterAvailable: Boolean,
    ) : SDMTool.State

    data class Data(
        val filterContents: Collection<FilterContent>
    ) {
        val totalSize: Long get() = filterContents.sumOf { it.size }
        val totalCount: Int get() = filterContents.sumOf { it.items.size }
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: SystemCleaner): SDMTool
    }

    companion object {
        private val TAG = logTag("SystemCleaner")
    }
}