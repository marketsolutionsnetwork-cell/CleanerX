package com.cleanerx.app.main.ui.dashboard

import android.os.StatFs
import androidx.lifecycle.asLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.MainDirections
import com.cleanerx.app.analyzer.core.Analyzer
import com.cleanerx.app.analyzer.ui.AnalyzerDashCardVH
import com.cleanerx.app.appcleaner.core.AppCleaner
import com.cleanerx.app.appcleaner.core.hasData
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerOneClickTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerProcessingTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerScanTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerSchedulerTask
import com.cleanerx.app.appcleaner.core.tasks.AppCleanerTask
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.appcontrol.ui.AppControlDashCardVH
import com.cleanerx.app.common.SdmSeLinks
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.WebpageTool
import com.cleanerx.app.common.areas.DataAreaManager
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.common.debug.DebugCardProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.debug.recorder.core.RecorderModule
import com.cleanerx.app.common.debug.recorder.ui.DebugRecorderCardVH
import com.cleanerx.app.common.flow.intervalFlow
import com.cleanerx.app.common.flow.replayingShare
import com.cleanerx.app.common.flow.setupCommonEventHandlers
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.review.ReviewTool
import com.cleanerx.app.common.rngString
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.updater.UpdateService
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.common.upgrade.isPro
import com.cleanerx.app.corpsefinder.core.CorpseFinder
import com.cleanerx.app.corpsefinder.core.hasData
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderDeleteTask
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderOneClickTask
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderScanTask
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderSchedulerTask
import com.cleanerx.app.corpsefinder.core.tasks.CorpseFinderTask
import com.cleanerx.app.corpsefinder.core.tasks.UninstallWatcherTask
import com.cleanerx.app.deduplicator.core.Deduplicator
import com.cleanerx.app.deduplicator.core.hasData
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorDeleteTask
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorOneClickTask
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorScanTask
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorTask
import com.cleanerx.app.main.core.GeneralSettings
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.main.core.motd.MotdRepo
import com.cleanerx.app.main.core.release.ReleaseManager
import com.cleanerx.app.main.core.taskmanager.TaskManager
import com.cleanerx.app.main.core.taskmanager.getLatestResult
import com.cleanerx.app.main.storage.StorageManager
import com.cleanerx.app.main.ui.dashboard.items.DebugCardVH
import com.cleanerx.app.main.ui.dashboard.items.ErrorDataAreaVH
import com.cleanerx.app.main.ui.dashboard.items.MotdCardVH
import com.cleanerx.app.main.ui.dashboard.items.ReviewCardVH
import com.cleanerx.app.main.ui.dashboard.items.SetupCardVH
import com.cleanerx.app.main.ui.dashboard.items.StorageCardVH
import com.cleanerx.app.main.ui.dashboard.items.TitleCardVH
import com.cleanerx.app.main.ui.dashboard.items.UpdateCardVH
import com.cleanerx.app.main.ui.dashboard.items.UpgradeCardVH
import com.cleanerx.app.scheduler.core.SchedulerManager
import com.cleanerx.app.scheduler.ui.SchedulerDashCardVH
import com.cleanerx.app.setup.SetupManager
import com.cleanerx.app.stats.core.StatsRepo
import com.cleanerx.app.stats.ui.StatsDashCardVH
import com.cleanerx.app.systemcleaner.core.SystemCleaner
import com.cleanerx.app.systemcleaner.core.hasData
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerOneClickTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerProcessingTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerScanTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerSchedulerTask
import com.cleanerx.app.systemcleaner.core.tasks.SystemCleanerTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlin.math.pow
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class DashboardViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val areaManager: DataAreaManager,
    private val taskManager: TaskManager,
    private val setupManager: SetupManager,
    private val corpseFinder: CorpseFinder,
    private val systemCleaner: SystemCleaner,
    private val appCleaner: AppCleaner,
    appControl: AppControl,
    analyzer: Analyzer,
    debugCardProvider: DebugCardProvider,
    private val deduplicator: Deduplicator,
    private val upgradeRepo: UpgradeRepo,
    private val generalSettings: GeneralSettings,
    private val webpageTool: WebpageTool,
    schedulerManager: SchedulerManager,
    private val updateService: UpdateService,
    private val recorderModule: RecorderModule,
    private val motdRepo: MotdRepo,
    private val releaseManager: ReleaseManager,
    private val reviewTool: ReviewTool,
    statsRepo: StatsRepo,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    init {
        if (!generalSettings.isOnboardingCompleted.valueBlocking) {
            DashboardFragmentDirections.actionDashboardFragmentToOnboardingWelcomeFragment().navigate()
        } else {
            launch {
                releaseManager.checkEarlyAdopter()
            }
        }
    }

    private val refreshTrigger = MutableStateFlow(rngString)
    private val storageRefreshTrigger = MutableStateFlow(rngString)

    val events = SingleLiveEvent<DashboardEvents>()

    @Inject lateinit var storageManager: StorageManager

    // ==================== STORAGE ANALYZER SECTION ====================
    private val storageItem: Flow<StorageCardVH.Item?> = flow {
        while (true) {
            try {
                val storageInfo = getStorageInfo()
                emit(storageInfo)
                delay(60000)
            } catch (e: Exception) {
                log(TAG, WARN) { "Storage analyzer failed: ${e.asLog()}" }
                emit(null)
            }
        }
    }
        .onStart { emit(null) }
        .replayingShare(vmScope)

    private suspend fun getStorageInfo(): StorageCardVH.Item? {
        return withContext(Dispatchers.IO) {
            try {
                val stat = StatFs(File("/storage/emulated/0").path)
                val blockSize = stat.blockSizeLong
                val totalBlocks = stat.blockCountLong
                val availableBlocks = stat.availableBlocksLong

                val total = blockSize * totalBlocks
                val free = blockSize * availableBlocks
                val used = total - free
                val percentUsed = if (total > 0) ((used.toDouble() / total) * 100).toInt() else 0

                StorageCardVH.Item(
                    storageType = StorageCardVH.StorageType.INTERNAL,  // اضافه کردن این خط
                    total = total,
                    used = used,
                    free = free,
                    percentUsed = percentUsed,
                    onClick = {
                        DashboardFragmentDirections
                            .actionDashboardFragmentToDeviceStorageFragment()
                            .navigate()
                    },
                    onRefresh = {
                        refreshStorage()
                    },
                    // اضافه کردن پارامترهای دیگر
                    onLongClick = {
                        // Long click action
                        log(TAG, INFO) { "Storage card long clicked" }
                    },
                    onQuickCleanup = {
                        // Quick cleanup action
                        events.postValue(DashboardEvents.TodoHint)
                    },
                    onViewDetails = {
                        DashboardFragmentDirections
                            .actionDashboardFragmentToDeviceStorageFragment()
                            .navigate()
                    }
                )
            } catch (e: Exception) {
                log(TAG, WARN) { "Failed to get storage info: ${e.asLog()}" }
                null
            }
        }
    }

    private fun refreshStorage() {
        launch {
            storageRefreshTrigger.value = rngString
        }
    }
    // ==================== END STORAGE ANALYZER SECTION ====================

    private val updateInfo: Flow<UpdateCardVH.Item?> = updateService.availableUpdate
        .map { update ->
            if (update == null) {
                log(TAG, INFO) { "No update available" }
                return@map null
            }

            try {
                return@map UpdateCardVH.Item(
                    update = update,
                    onDismiss = {
                        launch {
                            updateService.dismissUpdate(update)
                            updateService.refresh()
                        }
                    },
                    onViewUpdate = {
                        launch { updateService.viewUpdate(update) }
                    },
                    onUpdate = {
                        launch { updateService.startUpdate(update) }
                    }
                )
            } catch (e: Exception) {
                log(TAG, WARN) { "Update check failed: ${e.asLog()}" }
                return@map null
            }
        }
        .onStart { emit(null) }

    private val upgradeInfo: Flow<UpgradeRepo.Info?> = upgradeRepo.upgradeInfo
        .map {
            @Suppress("USELESS_CAST")
            it as UpgradeRepo.Info?
        }
        .setupCommonEventHandlers(TAG) { "upgradeInfo" }
        .replayingShare(vmScope)

    private val easterEggTriggered = MutableStateFlow(false)

    private val titleCardItem = combine(
        upgradeInfo,
        taskManager.state,
    ) { upgradeInfo, taskState ->
        TitleCardVH.Item(
            upgradeInfo = upgradeInfo,
            webpageTool = webpageTool,
            isWorking = !taskState.isIdle,
            onRibbonClicked = { webpageTool.open(SdmSeLinks.ISSUES) },
            onMascotTriggered = { easterEggTriggered.value = it }
        )
    }

    private val corpseFinderItem: Flow<DashboardToolCard.Item> = combine(
        (corpseFinder.state as Flow<CorpseFinder.State?>).onStart { emit(null) },
        taskManager.state.map { it.getLatestResult(SDMTool.Type.CORPSEFINDER) },
    ) { state, lastResult ->
        DashboardToolCard.Item(
            toolType = SDMTool.Type.CORPSEFINDER,
            isInitializing = state == null,
            result = lastResult,
            progress = state?.progress,
            showProRequirement = false,
            onScan = {
                launch { submitTask(CorpseFinderScanTask()) }
            },
            onDelete = {
                val task = CorpseFinderDeleteTask()
                events.postValue(DashboardEvents.CorpseFinderDeleteConfirmation(task))
            }.takeIf { state?.data?.hasData == true },
            onCancel = {
                launch { taskManager.cancel(SDMTool.Type.CORPSEFINDER) }
            },
            onViewTool = { showCorpseFinder() },
            onViewDetails = {
                DashboardFragmentDirections.actionDashboardFragmentToCorpseFinderDetailsFragment().navigate()
            },
        )
    }

    private val systemCleanerItem: Flow<DashboardToolCard.Item> = combine(
        (systemCleaner.state as Flow<SystemCleaner.State?>).onStart { emit(null) },
        taskManager.state.map { it.getLatestResult(SDMTool.Type.SYSTEMCLEANER) },
    ) { state, lastResult ->
        DashboardToolCard.Item(
            toolType = SDMTool.Type.SYSTEMCLEANER,
            isInitializing = state == null,
            result = lastResult,
            progress = state?.progress,
            showProRequirement = false,
            onScan = {
                launch { submitTask(SystemCleanerScanTask()) }
            },
            onDelete = {
                val task = SystemCleanerProcessingTask()
                events.postValue(DashboardEvents.SystemCleanerDeleteConfirmation(task))
            }.takeIf { state?.data?.hasData == true },
            onCancel = {
                launch { taskManager.cancel(SDMTool.Type.SYSTEMCLEANER) }
            },
            onViewTool = { showSystemCleaner() },
            onViewDetails = {
                DashboardFragmentDirections.actionDashboardFragmentToSystemCleanerDetailsFragment().navigate()
            },
        )
    }

    private val appCleanerItem: Flow<DashboardToolCard.Item> = combine(
        (appCleaner.state as Flow<AppCleaner.State?>).onStart { emit(null) },
        taskManager.state.map { it.getLatestResult(SDMTool.Type.APPCLEANER) },
        upgradeInfo.map { it?.isPro ?: false },
    ) { state, lastResult, isPro ->
        DashboardToolCard.Item(
            toolType = SDMTool.Type.APPCLEANER,
            isInitializing = state == null,
            result = lastResult,
            progress = state?.progress,
            showProRequirement = !isPro,
            onScan = {
                launch { submitTask(AppCleanerScanTask()) }
            },
            onDelete = {
                val task = AppCleanerProcessingTask()
                events.postValue(DashboardEvents.AppCleanerDeleteConfirmation(task))
            }.takeIf { state?.data?.hasData == true },
            onCancel = {
                launch { taskManager.cancel(SDMTool.Type.APPCLEANER) }
            },
            onViewTool = { showAppCleaner() },
            onViewDetails = {
                DashboardFragmentDirections.actionDashboardFragmentToAppCleanerDetailsFragment().navigate()
            },
        )
    }

    private val deduplicatorItem: Flow<DashboardToolCard.Item?> = combine(
        (deduplicator.state as Flow<Deduplicator.State?>).onStart { emit(null) },
        taskManager.state.map { it.getLatestResult(SDMTool.Type.DEDUPLICATOR) },
        upgradeInfo.map { it?.isPro ?: false },
    ) { state, lastResult, isPro ->
        DashboardToolCard.Item(
            toolType = SDMTool.Type.DEDUPLICATOR,
            isInitializing = state == null,
            result = lastResult,
            progress = state?.progress,
            showProRequirement = !isPro,
            onScan = {
                launch { submitTask(DeduplicatorScanTask()) }
            },
            onDelete = {
                launch {
                    val event = DashboardEvents.DeduplicatorDeleteConfirmation(
                        task = DeduplicatorDeleteTask(),
                        clusters = deduplicator.state.first().data?.clusters?.sortedByDescending { it.averageSize }
                    )
                    events.postValue(event)
                }
            }.takeIf { state?.data?.hasData == true },
            onCancel = {
                launch { taskManager.cancel(SDMTool.Type.DEDUPLICATOR) }
            },
            onViewTool = { showDeduplicator() },
            onViewDetails = {
                DashboardFragmentDirections.actionDashboardFragmentToDeduplicatorDetailsFragment().navigate()
            },
        )
    }

    private val appControlItem: Flow<AppControlDashCardVH.Item?> = (appControl.state as Flow<AppControl.State?>)
        .onStart { emit(null) }
        .mapLatest { state ->
            AppControlDashCardVH.Item(
                isInitializing = state == null,
                data = state?.data,
                progress = state?.progress,
                onViewDetails = {
                    DashboardFragmentDirections.actionDashboardFragmentToAppControlListFragment().navigate()
                }
            )
        }

    private val analyzerItem: Flow<AnalyzerDashCardVH.Item?> = combine(
        analyzer.data,
        analyzer.progress,
    ) { data, progress ->
        AnalyzerDashCardVH.Item(
            data = data,
            progress = progress,
            onViewDetails = {
                DashboardFragmentDirections.actionDashboardFragmentToDeviceStorageFragment().navigate()
            }
        )
    }

    private val schedulerItem: Flow<SchedulerDashCardVH.Item?> = combine(
        schedulerManager.state,
        taskManager.state,
    ) { schedulerState, taskState ->
        SchedulerDashCardVH.Item(
            schedulerState = schedulerState,
            taskState = taskState,
            onManageClicked = {
                DashboardFragmentDirections.actionDashboardFragmentToSchedulerManagerFragment().navigate()
            }
        )
    }

    private val dataAreaItem: Flow<ErrorDataAreaVH.Item?> = areaManager.latestState
        .map {
            if (it == null) return@map null
            if (it.areas.isNotEmpty()) return@map null
            ErrorDataAreaVH.Item(
                state = it,
                onReload = {
                    launch {
                        areaManager.reload()
                    }
                },
            )
        }

    private val motdItem: Flow<MotdCardVH.Item?> = motdRepo.motd
        .map {
            if (it == null) return@map null
            MotdCardVH.Item(
                state = it,
                onPrimary = {
                    launch {
                        it.motd.primaryLink?.let { webpageTool.open(it) }
                    }
                },
                onTranslate = {
                    launch {
                        webpageTool.open(it.translationUrl)
                    }
                },
                onDismiss = {
                    launch { motdRepo.dismiss(it.id) }
                }
            )
        }

    private val setupCardItem: Flow<SetupCardVH.Item?> = setupManager.state
        .flatMapLatest { setupState ->
            if (setupState.isDone || setupState.isDismissed) return@flatMapLatest flowOf(null)

            val item = SetupCardVH.Item(
                setupState = setupState,
                onDismiss = {
                    setupManager.setDismissed(true)
                    events.postValue(DashboardEvents.SetupDismissHint)
                },
                onContinue = { MainDirections.goToSetup().navigate() }
            )

            if (setupState.isIncomplete) return@flatMapLatest flowOf(item)

            if (!setupState.isLoading) return@flatMapLatest flowOf(null)

            intervalFlow(1.seconds).map {
                val now = Instant.now()
                val loadingStart = setupState.startedLoadingAt ?: now
                if (Duration.between(loadingStart, now) >= Duration.ofSeconds(5)) {
                    item
                } else {
                    null
                }
            }
        }

    private val reviewItem: Flow<ReviewCardVH.Item?> = reviewTool.state.map { state ->
        if (!state.shouldAskForReview) return@map null

        ReviewCardVH.Item(
            onReview = {
                launch { reviewTool.reviewNow(it) }
            },
            onDismiss = {
                launch { reviewTool.dismiss() }
            }
        )
    }

    private val statsItem: Flow<StatsDashCardVH.Item?> = combine(
        statsRepo.state,
        upgradeInfo.map { it?.isPro ?: false },
    ) { state, isPro ->
        if (state.isEmpty) return@combine null
        StatsDashCardVH.Item(
            state = state,
            showProRequirement = !isPro,
            onViewAction = {
                if (isPro) {
                    DashboardFragmentDirections.actionDashboardFragmentToReportsFragment()
                } else {
                    MainDirections.goToUpgradeFragment()
                }.navigate()
            }
        )
    }

    private val storageWithRefresh: Flow<Pair<StorageCardVH.Item?, String>> =
        combine(storageItem, refreshTrigger) { storage, refresh ->
            storage to refresh
        }

    // 2. حالا در listStateInternal از این ترکیب استفاده کن
    private val listStateInternal: Flow<ListState> = com.cleanerx.app.common.flow.combine(
        recorderModule.state,
        debugCardProvider.create(this),
        titleCardItem,
        upgradeInfo,
        updateInfo,
        setupCardItem,
        dataAreaItem,
        corpseFinderItem,
        systemCleanerItem,
        appCleanerItem,
        deduplicatorItem,
        appControlItem,
        analyzerItem,
        schedulerItem,
        motdItem,
        reviewItem,
        statsItem,
        storageWithRefresh,  // <-- این جای دو تا رو گرفته
        easterEggTriggered,
    ) { recorderState: RecorderModule.State,
        debugItem: DebugCardVH.Item?,
        titleInfo: TitleCardVH.Item,
        upgradeInfo: UpgradeRepo.Info?,
        updateInfo: UpdateCardVH.Item?,
        setupItem: SetupCardVH.Item?,
        dataAreaError: ErrorDataAreaVH.Item?,
        corpseFinderItem: DashboardToolCard.Item?,
        systemCleanerItem: DashboardToolCard.Item?,
        appCleanerItem: DashboardToolCard.Item?,
        deduplicatorItem: DashboardToolCard.Item?,
        appControlItem: AppControlDashCardVH.Item?,
        analyzerItem: AnalyzerDashCardVH.Item?,
        schedulerItem: SchedulerDashCardVH.Item?,
        motdItem: MotdCardVH.Item?,
        reviewItem: ReviewCardVH.Item?,
        statsItem: StatsDashCardVH.Item?,
        storageWithRefresh: Pair<StorageCardVH.Item?, String>,
        easterEggTriggered,
        ->
        val (storageItem, _) = storageWithRefresh
        val items = mutableListOf<DashboardAdapter.Item>(titleInfo)

        val noError = dataAreaError == null

        val anyInitializing = setOfNotNull(
            corpseFinderItem?.isInitializing,
            systemCleanerItem?.isInitializing,
            appCleanerItem?.isInitializing,
            deduplicatorItem?.isInitializing,
            appControlItem?.isInitializing,
        ).any { it }

        if (motdItem == null && updateInfo == null && setupItem == null && noError && reviewItem != null && !anyInitializing) {
            log(TAG, INFO) { "Showing review item" }
            items.add(reviewItem)
        } else if (reviewItem != null) {
            log(TAG) { "Could show review item but other high priority items are currently being shown" }
        }

        motdItem?.let { items.add(it) }
        updateInfo?.let { items.add(it) }
        setupItem?.let { items.add(it) }
        dataAreaError?.let { items.add(it) }

        // اضافه کردن کارت Storage بعد از setup و قبل از tools
        storageItem?.let { items.add(it) }

        corpseFinderItem?.let { items.add(it) }
        systemCleanerItem?.let { items.add(it) }
        appCleanerItem?.let { items.add(it) }
        deduplicatorItem?.let { items.add(it) }
        appControlItem?.let { items.add(it) }
        analyzerItem?.let { items.add(it) }

        schedulerItem?.let { items.add(it) }

        statsItem?.let { items.add(it) }

        upgradeInfo
            ?.takeIf { !it.isPro }
            ?.let {
                UpgradeCardVH.Item(
                    onUpgrade = { MainDirections.goToUpgradeFragment().navigate() }
                )
            }
            ?.run { items.add(this) }

        recorderState
            .takeIf { it.isRecording || debugItem != null }
            ?.let {
                val item = DebugRecorderCardVH.Item(
                    webpageTool = webpageTool,
                    state = it,
                    onToggleRecording = {
                        if (it.isRecording) {
                            launch { recorderModule.stopRecorder() }
                        } else {
                            launch { recorderModule.startRecorder() }
                        }
                    }
                )
                if (it.isRecording) items.add(1, item) else items.add(item)
            }

        debugItem?.let { items.add(it) }

        ListState(
            items = items,
            isEasterEgg = easterEggTriggered,
        )
    }
        .throttleLatest(500)
        .replayingShare(vmScope)

    val listState = listStateInternal.asLiveData()

    data class ListState(
        val items: List<DashboardAdapter.Item>,
        val isEasterEgg: Boolean = false,
    )

    data class BottomBarState(
        val isReady: Boolean,
        val actionState: Action,
        val activeTasks: Int,
        val queuedTasks: Int,
        val totalItems: Int,
        val totalSize: Long,
        val upgradeInfo: UpgradeRepo.Info?,
    ) {
        enum class Action {
            SCAN,
            DELETE,
            ONECLICK,
            WORKING,
            WORKING_CANCELABLE
        }
    }

    val bottomBarState = com.cleanerx.app.common.flow.combine(
        upgradeInfo,
        taskManager.state,
        corpseFinder.state,
        systemCleaner.state,
        appCleaner.state,
        generalSettings.enableDashboardOneClick.flow,
        listStateInternal.map { state -> state.items.any { it is MainActionItem } },
    ) { upgradeInfo,
        taskState,
        corpseState,
        filterState,
        junkState,
        oneClickMode,
        listIsReady ->

        val actionState: BottomBarState.Action = when {
            taskState.hasCancellable -> BottomBarState.Action.WORKING_CANCELABLE
            !taskState.isIdle -> BottomBarState.Action.WORKING
            corpseState.data.hasData || filterState.data.hasData || junkState.data.hasData -> BottomBarState.Action.DELETE
            oneClickMode -> BottomBarState.Action.ONECLICK
            else -> BottomBarState.Action.SCAN
        }
        val activeTasks = taskState.tasks.filter { it.isActive }.size
        val queuedTasks = taskState.tasks.filter { it.isQueued }.size
        val totalItems =
            (corpseState.data?.totalCount ?: 0) + (filterState.data?.totalCount ?: 0) + (junkState.data?.totalCount
                ?: 0)
        val totalSize =
            (corpseState.data?.totalSize ?: 0L) + (filterState.data?.totalSize ?: 0L) + (junkState.data?.totalSize
                ?: 0L)
        BottomBarState(
            isReady = listIsReady,
            actionState = actionState,
            activeTasks = activeTasks,
            queuedTasks = queuedTasks,
            totalItems = totalItems,
            totalSize = totalSize,
            upgradeInfo = upgradeInfo,
        )
    }
        .asLiveData2()

    fun mainAction(actionState: BottomBarState.Action) {
        log(TAG) { "mainAction(actionState=$actionState)" }
        launch {
            if (!generalSettings.oneClickCorpseFinderEnabled.value()) {
                log(VERBOSE) { "CorpseFinder is disabled one-click mode." }
                return@launch
            }

            when (actionState) {
                BottomBarState.Action.SCAN -> submitTask(CorpseFinderScanTask())
                BottomBarState.Action.WORKING_CANCELABLE -> taskManager.cancel(SDMTool.Type.CORPSEFINDER)
                BottomBarState.Action.WORKING -> {}
                BottomBarState.Action.DELETE -> if (corpseFinder.state.first().data != null) {
                    submitTask(CorpseFinderDeleteTask())
                }

                BottomBarState.Action.ONECLICK -> submitTask(CorpseFinderOneClickTask())
            }
        }
        launch {
            if (!generalSettings.oneClickSystemCleanerEnabled.value()) {
                log(VERBOSE) { "SystemCleaner is disabled one-click mode." }
                return@launch
            }

            when (actionState) {
                BottomBarState.Action.SCAN -> submitTask(SystemCleanerScanTask())
                BottomBarState.Action.WORKING_CANCELABLE -> taskManager.cancel(SDMTool.Type.SYSTEMCLEANER)
                BottomBarState.Action.WORKING -> {}
                BottomBarState.Action.DELETE -> if (systemCleaner.state.first().data != null) {
                    submitTask(SystemCleanerProcessingTask())
                }

                BottomBarState.Action.ONECLICK -> submitTask(SystemCleanerOneClickTask())
            }
        }
        launch {
            if (!generalSettings.oneClickAppCleanerEnabled.value()) {
                log(VERBOSE) { "AppCleaner is disabled one-click mode." }
                return@launch
            }

            when (actionState) {
                BottomBarState.Action.SCAN -> submitTask(AppCleanerScanTask())
                BottomBarState.Action.WORKING_CANCELABLE -> taskManager.cancel(SDMTool.Type.APPCLEANER)
                BottomBarState.Action.WORKING -> {}
                BottomBarState.Action.DELETE -> {
                    if (appCleaner.state.first().data != null && upgradeRepo.isPro()) {
                        submitTask(AppCleanerProcessingTask())
                    } else if (appCleaner.state.first().data.hasData && !corpseFinder.state.first().data.hasData && !systemCleaner.state.first().data.hasData) {
                        MainDirections.goToUpgradeFragment().navigate()
                    }
                }

                BottomBarState.Action.ONECLICK -> {
                    if (upgradeRepo.isPro()) {
                        submitTask(AppCleanerOneClickTask())
                    } else if (appCleaner.state.first().data.hasData && !corpseFinder.state.first().data.hasData && !systemCleaner.state.first().data.hasData) {
                        MainDirections.goToUpgradeFragment().navigate()
                    }
                }
            }
        }
        launch {
            if (!generalSettings.oneClickDeduplicatorEnabled.value()) {
                log(VERBOSE) { "Deduplicator is disabled one-click mode." }
                return@launch
            }

            when (actionState) {
                BottomBarState.Action.SCAN -> submitTask(DeduplicatorScanTask())
                BottomBarState.Action.WORKING_CANCELABLE -> taskManager.cancel(SDMTool.Type.DEDUPLICATOR)
                BottomBarState.Action.WORKING -> {}
                BottomBarState.Action.DELETE -> if (deduplicator.state.first().data != null) {
                    submitTask(DeduplicatorDeleteTask())
                }

                BottomBarState.Action.ONECLICK -> submitTask(DeduplicatorOneClickTask())
            }
        }
    }

    fun confirmCorpseDeletion() = launch {
        log(TAG, INFO) { "confirmCorpseDeletion()" }
        submitTask(CorpseFinderDeleteTask())
    }

    fun showCorpseFinder() {
        log(TAG, INFO) { "showCorpseFinderDetails()" }
        DashboardFragmentDirections.actionDashboardFragmentToCorpseFinderListFragment().navigate()
    }

    fun confirmFilterContentDeletion() = launch {
        log(TAG, INFO) { "confirmFilterContentDeletion()" }
        submitTask(SystemCleanerProcessingTask())
    }

    fun showSystemCleaner() {
        log(TAG, INFO) { "showSystemCleanerDetails()" }
        DashboardFragmentDirections.actionDashboardFragmentToSystemCleanerListFragment().navigate()
    }

    fun confirmAppJunkDeletion() = launch {
        log(TAG, INFO) { "confirmAppJunkDeletion()" }
        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }
        submitTask(AppCleanerProcessingTask())
    }

    fun showAppCleaner() {
        log(TAG, INFO) { "showAppCleanerDetails()" }
        DashboardFragmentDirections.actionDashboardFragmentToAppCleanerListFragment().navigate()
    }

    fun showDeduplicator() {
        log(TAG, INFO) { "showDeduplicatorDetails()" }
        DashboardFragmentDirections.actionDashboardFragmentToDeduplicatorListFragment().navigate()
    }

    fun confirmDeduplicatorDeletion() = launch {
        log(TAG, INFO) { "confirmDeduplicatorDeletion()" }
        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }
        submitTask(DeduplicatorDeleteTask())
    }

    fun undoSetupHide() = launch {
        log(TAG) { "undoSetupHide()" }
        setupManager.setDismissed(false)
    }

    private suspend fun submitTask(task: SDMTool.Task) {
        log(TAG, VERBOSE) { "Submitting $task" }
        val result = taskManager.submit(task)
        log(TAG, VERBOSE) { "Task result for $task was $result" }
        when (result) {
            is CorpseFinderTask.Result -> when (result) {
                is CorpseFinderScanTask.Success -> {}
                is UninstallWatcherTask.Success -> {}
                is CorpseFinderSchedulerTask.Success -> {}
                is CorpseFinderDeleteTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
                is CorpseFinderOneClickTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
            }

            is SystemCleanerTask.Result -> when (result) {
                is SystemCleanerScanTask.Success -> {}
                is SystemCleanerSchedulerTask.Success -> {}
                is SystemCleanerProcessingTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
                is SystemCleanerOneClickTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
            }

            is AppCleanerTask.Result -> when (result) {
                is AppCleanerScanTask.Success -> {}
                is AppCleanerSchedulerTask.Success -> {}
                is AppCleanerProcessingTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
                is AppCleanerOneClickTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
            }

            is DeduplicatorTask.Result -> when (result) {
                is DeduplicatorScanTask.Success -> {}
                is DeduplicatorDeleteTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
                is DeduplicatorOneClickTask.Success -> events.postValue(DashboardEvents.TaskResult(result))
            }
        }
    }

    companion object {
        private val TAG = logTag("Dashboard", "ViewModel")
    }
}