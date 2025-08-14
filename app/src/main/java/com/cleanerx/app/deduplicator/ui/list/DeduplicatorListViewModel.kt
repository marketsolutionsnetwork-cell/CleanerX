package com.cleanerx.app.deduplicator.ui.list

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.MainDirections
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.previews.PreviewOptions
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.ui.LayoutMode
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.common.upgrade.isPro
import com.cleanerx.app.deduplicator.core.Deduplicator
import com.cleanerx.app.deduplicator.core.DeduplicatorSettings
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.hasData
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorDeleteTask
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class DeduplicatorListViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val deduplicator: Deduplicator,
    private val settings: DeduplicatorSettings,
    private val taskManager: TaskManager,
    private val upgradeRepo: UpgradeRepo,
) : ViewModel3(dispatcherProvider) {

    init {
        deduplicator.state
            .map { it.data }
            .filter { !it.hasData }
            .take(1)
            .onEach { popNavStack() }
            .launchInViewModel()
    }

    val events = SingleLiveEvent<DeduplicatorListEvents>()

    val layoutMode: LayoutMode
        get() = settings.layoutMode.valueBlocking

    val state = combine(
        deduplicator.state.map { it.data }.filterNotNull(),
        deduplicator.progress,
        settings.layoutMode.flow,
    ) { data, progress, layoutMode ->
        val rows = data.clusters
            .sortedByDescending { it.averageSize }
            .map { cluster ->
                when (layoutMode) {
                    LayoutMode.LINEAR -> DeduplicatorListLinearVH.Item(
                        cluster = cluster,
                        onItemClicked = { delete(setOf(it)) },
                        onDupeClicked = { delete(setOf(it)) },
                        onPreviewClicked = { item ->
                            val options = PreviewOptions(
                                paths = item.cluster.groups.flatMap { gr -> gr.duplicates.map { it.path } }
                            )
                            events.postValue(DeduplicatorListEvents.PreviewEvent(options))
                        },
                        onItemPreviewClick = { item ->
                            val paths = item.cluster.groups.flatMap { gr -> gr.duplicates.map { it.path } }
                            val options = PreviewOptions(
                                paths = paths,
                                position = paths.indexOf(item.dupe.path)
                            )
                            events.postValue(DeduplicatorListEvents.PreviewEvent(options))
                        }
                    )

                    LayoutMode.GRID -> DeduplicatorListGridVH.Item(
                        cluster = cluster,
                        onItemClicked = { delete(setOf(it)) },
                        onFooterClicked = { showDetails(cluster.identifier) },
                        onPreviewClicked = { item ->
                            val options = PreviewOptions(
                                paths = item.cluster.groups.flatMap { gr -> gr.duplicates.map { it.path } }
                            )
                            events.postValue(DeduplicatorListEvents.PreviewEvent(options))
                        }
                    )
                }
            }
        State(rows, progress, layoutMode)
    }.asLiveData2()

    data class State(
        val items: List<DeduplicatorListAdapter.Item>,
        val progress: Progress.Data? = null,
        val layoutMode: LayoutMode,
    )

    fun delete(
        items: Collection<DeduplicatorListLinearSubAdapter.Item>,
        confirmed: Boolean = false,
    ) = launch {
        log(TAG, INFO) { "delete(): ${items.size} confirmed=$confirmed" }

        if (!confirmed) {
            val event = DeduplicatorListEvents.ConfirmDupeDeletion(items)
            events.postValue(event)
            return@launch
        }

        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }

        val mode: DeduplicatorDeleteTask.TargetMode = DeduplicatorDeleteTask.TargetMode.Duplicates(
            targets = items.map { it.dupe.identifier }.toSet(),
        )

        taskManager.submit(DeduplicatorDeleteTask(mode = mode))
    }

    fun delete(
        items: Collection<DeduplicatorListAdapter.Item>,
        confirmed: Boolean = false,
        deleteAll: Boolean = false,
    ) = launch {
        log(TAG, INFO) { "delete(): ${items.size} confirmed=$confirmed" }

        if (!confirmed) {
            val event = DeduplicatorListEvents.ConfirmDeletion(items, settings.allowDeleteAll.value())
            events.postValue(event)
            return@launch
        }

        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }

        val mode: DeduplicatorDeleteTask.TargetMode = DeduplicatorDeleteTask.TargetMode.Clusters(
            targets = items.map { it.cluster.identifier }.toSet(),
            deleteAll = deleteAll,
        )

        taskManager.submit(DeduplicatorDeleteTask(mode = mode))
    }

    fun exclude(items: Collection<DeduplicatorListAdapter.Item>) = launch {
        log(TAG, INFO) { "exclude(): ${items.size}" }
        val targets = items.map { it.cluster.identifier }.toSet()
        deduplicator.exclude(targets)
        events.postValue(DeduplicatorListEvents.ExclusionsCreated(items.sumOf { it.cluster.count }))
    }

    fun showDetails(id: Duplicate.Cluster.Id) = launch {
        log(TAG, INFO) { "showDetails(id=$id)" }
        DeduplicatorListFragmentDirections.actionDeduplicatorListFragmentToDeduplicatorDetailsFragment(
            identifier = id
        ).navigate()
    }

    fun toggleLayoutMode() = launch {
        log(TAG) { "toggleLayoutMode()" }
        when (settings.layoutMode.value()) {
            LayoutMode.LINEAR -> settings.layoutMode.value(LayoutMode.GRID)
            LayoutMode.GRID -> settings.layoutMode.value(LayoutMode.LINEAR)
        }
    }

    companion object {
        private val TAG = logTag("Deduplicator", "DuplicateGroupList", "ViewModel")
    }
}