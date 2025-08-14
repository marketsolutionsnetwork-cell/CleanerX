package com.cleanerx.app.appcleaner.core

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.appcleaner.core.forensics.filter.DefaultCachesPublicFilter
import com.cleanerx.app.appcleaner.core.scanner.AppScanner
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerOneClickTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerProcessingTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerScanTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerSchedulerTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerTask
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.isAncestorOf
import com.cleanerx.app.common.files.matches
import com.cleanerx.app.common.flow.replayingShare
import com.cleanerx.app.common.forensics.FileForensics
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.progress.increaseProgress
import com.cleanerx.app.common.progress.updateProgressCount
import com.cleanerx.app.common.progress.updateProgressPrimary
import com.cleanerx.app.common.progress.updateProgressSecondary
import com.cleanerx.app.common.progress.withProgress
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.sharedresource.SharedResource
import com.cleanerx.app.common.sharedresource.keepResourceHoldersAlive
import com.cleanerx.app.common.shell.ShellOps
import com.cleanerx.app.exclusion.core.ExclusionManager
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.PathExclusion
import com.cleanerx.app.exclusion.core.types.PkgExclusion
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.setup.IncompleteSetupException
import com.cleanerx.app.setup.SetupModule
import com.cleanerx.app.setup.inventory.InventorySetupModule
import com.cleanerx.app.setup.isComplete
import com.cleanerx.app.setup.usagestats.UsageStatsSetupModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class AppCleaner @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    private val fileForensics: FileForensics,
    private val appScannerProvider: Provider<AppScanner>,
    private val inaccessibleDeleterProvider: Provider<InaccessibleDeleter>,
    private val exclusionManager: ExclusionManager,
    private val gatewaySwitch: GatewaySwitch,
    private val pkgOps: PkgOps,
    usageStatsSetupModule: UsageStatsSetupModule,
    rootManager: RootManager,
    adbManager: AdbManager,
    private val shellOps: ShellOps,
    private val filterFactories: Set<@JvmSuppressWildcards ExpendablesFilter.Factory>,
    private val appInventorySetupModule: InventorySetupModule,
) : SDMTool, Progress.Client {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope)

    private val progressPub = MutableStateFlow<Progress.Data?>(null)
    override val progress: Flow<Progress.Data?> = progressPub
    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    private val internalData = MutableStateFlow(null as Data?)

    override val type: SDMTool.Type = SDMTool.Type.APPCLEANER

    override val state: Flow<State> = combine(
        usageStatsSetupModule.state,
        rootManager.useRoot,
        adbManager.useAdb,
        internalData,
        progress,
    ) { usageState, useRoot, useAdb, data, progress ->
        State(
            data = data,
            progress = progress,
            isRunningAppsDetectionAvailable = usageState.isComplete || useRoot || useAdb,
            isOtherUsersAvailable = useRoot,
            isInaccessibleCacheAvailable = usageState.isComplete || useRoot || useAdb,
            isAcsRequired = !useRoot
        )
    }.replayingShare(appScope)

    private val toolLock = Mutex()
    override suspend fun submit(task: SDMTool.Task): SDMTool.Task.Result = toolLock.withLock {
        task as AppCleanerTask
        log(TAG) { "submit(): Starting...$task" }
        updateProgress { Progress.Data() }
        try {
            val result = keepResourceHoldersAlive(fileForensics, gatewaySwitch, pkgOps, shellOps) {
                when (task) {
                    is AppCleanerScanTask -> performScan(task)
                    is AppCleanerProcessingTask -> performProcessing(task)
                    is AppCleanerSchedulerTask -> {
                        performScan()
                        performProcessing(
                            AppCleanerProcessingTask(
                                useAutomation = task.useAutomation,
                                isBackground = true,
                            )
                        ).let {
                            AppCleanerSchedulerTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths,
                            )
                        }
                    }

                    is AppCleanerOneClickTask -> {
                        performScan()
                        performProcessing().let {
                            AppCleanerOneClickTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths,
                            )
                        }
                    }
                }
            }
            log(TAG, INFO) { "submit() finished: $result" }
            result
        } finally {
            updateProgress { null }
        }
    }

    private suspend fun performScan(
        task: AppCleanerScanTask = AppCleanerScanTask()
    ): AppCleanerScanTask.Result {
        log(TAG, VERBOSE) { "performScan(): $task" }

        if (!appInventorySetupModule.isComplete()) {
            log(TAG, WARN) { "SetupModule INVENTORY is not complete" }
            throw IncompleteSetupException(SetupModule.Type.INVENTORY)
        }

        internalData.value = null

        val scanner = appScannerProvider.get()

        scanner.initialize()

        val results = scanner.withProgress(this) {
            scan()
        }

        log(TAG) { "Warming up fields..." }
        results.forEach { it.size }
        log(TAG) { "Field warm up done." }

        internalData.value = Data(
            junks = results,
        )

        return AppCleanerScanTask.Success(
            itemCount = results.sumOf { it.itemCount },
            recoverableSpace = results.sumOf { it.size },
        )
    }

    private suspend fun performProcessing(
        task: AppCleanerProcessingTask = AppCleanerProcessingTask()
    ): AppCleanerProcessingTask.Success {
        log(TAG, VERBOSE) { "performProcessing(): $task" }

        val snapshot = internalData.value ?: throw IllegalStateException("Data is null")

        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_preparing)
        updateProgressSecondary(CaString.EMPTY)
        updateProgressCount(Progress.Count.Indeterminate())

        val filters = filterFactories
            .map { it.create() }
            .onEach { it.initialize() }

        val accessibleDeletionMap = if (!task.onlyInaccessible) {
            val deletionMap = mutableMapOf<InstallId, Set<ExpendablesFilter.Match>>()

            val targetJunk = task.targetPkgs
                ?.map { tp -> snapshot.junks.single { it.identifier == tp } }
                ?: snapshot.junks

            updateProgressCount(Progress.Count.Percent(targetJunk.size))

            targetJunk
                .sortedByDescending { it.size }
                .forEach { appJunk ->
                    updateProgressPrimary(appJunk.label)

                    val targetFilters = task.targetFilters
                        ?: appJunk.expendables?.keys
                        ?: emptySet()

                    val allMatches = appJunk.expendables?.values?.flatten() ?: emptySet()

                    val targetMatches: Collection<ExpendablesFilter.Match> = task.targetContents
                        ?.map { tc ->
                            allMatches.single { tc.matches(it.path) }
                        }
                        ?: appJunk.expendables?.filterKeys { targetFilters.contains(it) }?.values?.flatten()
                        ?: emptySet()

                    val deleted = mutableSetOf<ExpendablesFilter.Match>()

                    targetMatches.groupBy { it.identifier }.forEach { (filterIdentifier, targets) ->
                        val filter = filters.singleOrNull { it.identifier == filterIdentifier }
                            ?: throw IllegalStateException("Can't find filter for $filterIdentifier")

                        updateProgressSecondary(com.cleanerx.app.common.R.string.general_progress_loading)
                        val currentProgress = progress.first()
                        filter.withProgress(
                            client = this,
                            onUpdate = { old, new ->
                                old?.copy(
                                    secondary = new?.primary ?: CaString.EMPTY,
                                    count = new?.count ?: Progress.Count.Indeterminate(),
                                )
                            },
                            onCompletion = { currentProgress }
                        ) {
                            val result = process(targets, allMatches)
                            log(TAG, INFO) {
                                "Processed ${result.success.size} targets in $filterIdentifier for ${appJunk.pkg}!"
                            }
                            if (result.failed.isNotEmpty()) {
                                log(TAG, WARN) {
                                    "${result.failed.size} targets failed to process in $filterIdentifier for ${appJunk.pkg}"
                                }
                            }
                            deleted.addAll(result.success)
                        }
                    }

                    deletionMap[appJunk.identifier] = deleted
                    increaseProgress()
                }

            deletionMap
        } else {
            emptyMap()
        }


        val acsResult = if (task.includeInaccessible) {
            inaccessibleDeleterProvider.get().withProgress(
                this,
                onCompletion = { it }
            ) {
                deleteInaccessible(
                    snapshot = snapshot,
                    targetPkgs = task.targetPkgs,
                    useAutomation = task.useAutomation,
                    isBackground = task.isBackground
                )
            }
        } else null

        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_filtering)
        updateProgressSecondary(CaString.EMPTY)

        val deleted = mutableSetOf<APath>()

        internalData.value = snapshot.copy(
            junks = snapshot.junks.map { appJunk ->
                updateProgressSecondary(appJunk.label)
                // Remove all files we deleted or children of deleted files

                val deletedInaccessible = mutableSetOf<ExpendablesFilter.Match>()

                val updatedExpendables = appJunk.expendables?.mapValues { (type, matches) ->
                    if (type == DefaultCachesPublicFilter::class && acsResult?.succesful?.contains(appJunk.identifier) == true) {
                        // It's inaccessible caches were deleted, this included the default public caches
                        return@mapValues emptySet<ExpendablesFilter.Match>()
                    }

                    matches.filter { match ->
                        val isDeleted = accessibleDeletionMap.getOrDefault(appJunk.identifier, emptySet()).any {
                            it.path.isAncestorOf(match.path) || it.path.matches(match.path)
                        }
                        if (isDeleted) {
                            deleted.add(match.path)
                            if (match.identifier == DefaultCachesPublicFilter::class) {
                                // We need path and size to update the size of `InaccessibleCache` later
                                deletedInaccessible.add(match)
                            }
                        }
                        !isDeleted
                    }
                }?.filterValues { it.isNotEmpty() }

                val updatedInaccessible = appJunk.inaccessibleCache?.let { inacc ->
                    if (acsResult?.succesful?.contains(appJunk.identifier) == true) {
                        // Inaccessible were deleted, `expendables` should have been updated correctly by above code
                        deleted.addAll(inacc.theoreticalPaths)
                        return@let null
                    }

                    val deletedSize = deletedInaccessible.sumOf { it.expectedGain }
                    inacc.copy(
                        totalSize = inacc.totalSize - deletedSize,
                        publicSize = inacc.publicSize?.let { it - deletedSize }?.coerceAtLeast(0L),
                    )
                }


                appJunk.copy(
                    expendables = updatedExpendables,
                    inaccessibleCache = updatedInaccessible,
                    acsError = acsResult?.failed?.get(appJunk.identifier),
                )
            }.filter { !it.isEmpty() }
        )

        // Force check via !! because we should not have ran automation for any junk without inaccessible data
        val automationSize = acsResult?.succesful
            ?.map { inaccessible -> snapshot.junks.single { it.identifier == inaccessible }.inaccessibleCache!! }
            ?.sumOf { it.totalSize }
            ?: 0L
        return AppCleanerProcessingTask.Success(
            affectedSpace = accessibleDeletionMap.values.sumOf { contents -> contents.sumOf { it.expectedGain } } + automationSize,
            affectedPaths = deleted,
        )
    }

    suspend fun exclude(identifiers: Set<InstallId>) = toolLock.withLock {
        log(TAG) { "exclude(): $identifiers" }

        // FIXME what about user specific exclusion?
        val exclusions = identifiers.map {
            PkgExclusion(
                pkgId = it.pkgId,
                tags = setOf(Exclusion.Tag.APPCLEANER),
            )
        }.toSet()
        exclusionManager.save(exclusions)

        val snapshot = internalData.value!!
        internalData.value = snapshot.copy(
            junks = snapshot.junks.filter { junk ->
                exclusions.none { it.match(junk.identifier.pkgId) }
            }
        )
    }

    suspend fun exclude(identifier: InstallId, exclsionTargets: Set<APath>) = toolLock.withLock {
        log(TAG) { "exclude(): $identifier, $exclsionTargets" }
        val exclusions = exclsionTargets.map {
            PathExclusion(
                path = it,
                tags = setOf(Exclusion.Tag.APPCLEANER),
            )
        }.toSet()
        exclusionManager.save(exclusions)

        val snapshot = internalData.value!!
        internalData.value = snapshot.copy(
            junks = snapshot.junks.map { junk ->
                if (junk.identifier == identifier) {
                    junk.copy(
                        expendables = junk.expendables?.entries
                            ?.map { entry ->
                                entry.key to entry.value.filter { match ->
                                    val hit = exclusions.any { it.match(match.path) }
                                    if (hit) log(TAG) { "exclude(): Excluded $match" }
                                    !hit
                                }
                            }
                            ?.filter { it.second.isNotEmpty() }
                            ?.toMap()
                    )
                } else {
                    junk
                }
            }
        )
    }

    data class State(
        val data: Data?,
        val progress: Progress.Data?,
        val isOtherUsersAvailable: Boolean,
        val isRunningAppsDetectionAvailable: Boolean,
        val isInaccessibleCacheAvailable: Boolean,
        val isAcsRequired: Boolean,
    ) : SDMTool.State

    data class Data(
        val junks: Collection<AppJunk>
    ) {
        val totalSize: Long get() = junks.sumOf { it.size }
        val totalCount: Int get() = junks.sumOf { it.itemCount }
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: AppCleaner): SDMTool
    }

    companion object {
        private val TAG = logTag("AppCleaner")
    }
}