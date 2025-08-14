package com.cleanerx.app.deduplicator.ui.details.cluster

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.MainDirections
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.previews.PreviewOptions
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.common.upgrade.isPro
import com.cleanerx.app.deduplicator.core.Deduplicator
import com.cleanerx.app.deduplicator.core.DeduplicatorSettings
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.scanner.checksum.ChecksumDuplicate
import com.cleanerx.app.deduplicator.core.scanner.phash.PHashDuplicate
import com.cleanerx.app.deduplicator.core.tasks.DeduplicatorDeleteTask
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ChecksumGroupFileVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ChecksumGroupHeaderVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.ClusterHeaderVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.PHashGroupFileVH
import com.cleanerx.app.deduplicator.ui.details.cluster.elements.PHashGroupHeaderVH
import com.cleanerx.app.main.core.taskmanager.TaskManager
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class ClusterViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val deduplicator: Deduplicator,
    private val settings: DeduplicatorSettings,
    private val taskManager: TaskManager,
    private val upgradeRepo: UpgradeRepo,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    private val args = ClusterFragmentArgs.fromSavedStateHandle(handle)

    val events = SingleLiveEvent<ClusterEvents>()

    private val clusterData = deduplicator.state
        .map { it.data }
        .filterNotNull()
        .map { data -> data.clusters.singleOrNull { it.identifier == args.identifier } }
        .filterNotNull()

    val state = combine(
        clusterData,
        deduplicator.progress,
        settings.allowDeleteAll.flow,
    ) { cluster, progress, allowDeleteAll ->
        val elements = mutableListOf<ClusterAdapter.Item>()

        ClusterHeaderVH.Item(
            cluster = cluster,
            onDeleteAllClicked = { delete(setOf(it)) },
            onExcludeClicked = { exclude(setOf(it)) },
        ).run { elements.add(this) }

        cluster.groups
            .sortedByDescending { it.totalSize }
            .flatMap { group ->
                val items = mutableListOf<ClusterAdapter.Item>()

                when (group.type) {
                    Duplicate.Type.CHECKSUM -> {
                        group as ChecksumDuplicate.Group
                        ChecksumGroupHeaderVH.Item(
                            group = group,
                            onItemClick = { delete(setOf(it)) },
                            onViewActionClick = { item ->
                                val options = PreviewOptions(
                                    paths = item.group.duplicates.map { it.path }
                                )
                                events.postValue(ClusterEvents.ViewDuplicate(options))
                            }
                        ).run { items.add(this) }
                        group.duplicates.map { dupe ->
                            ChecksumGroupFileVH.Item(
                                duplicate = dupe,
                                onItemClick = { delete(listOf(it)) }
                            )
                        }.run { items.addAll(this) }
                    }

                    Duplicate.Type.PHASH -> {
                        group as PHashDuplicate.Group
                        PHashGroupHeaderVH.Item(
                            group = group,
                            onItemClick = { delete(setOf(it)) },
                            onViewActionClick = { item ->
                                val paths = group.duplicates.map { it.path }
                                val options = PreviewOptions(
                                    paths = paths,
                                    position = paths.indexOf(item.path)
                                )
                                events.postValue(ClusterEvents.ViewDuplicate(options))
                            }
                        ).run { items.add(this) }
                        group.duplicates.map { dupe ->
                            PHashGroupFileVH.Item(
                                duplicate = dupe,
                                onItemClick = { delete(listOf(it)) },
                                onPreviewClick = { item ->
                                    val paths = group.duplicates.map { it.path }
                                    val options = PreviewOptions(
                                        paths = paths,
                                        position = paths.indexOf(item.path)
                                    )
                                    events.postValue(ClusterEvents.ViewDuplicate(options))
                                }
                            )
                        }.run { items.addAll(this) }
                    }
                }

                items
            }
            .run { elements.addAll(this) }

        State(
            elements = elements,
            progress = progress,
            allowDeleteAll = allowDeleteAll,
        )
    }.asLiveData2()

    data class State(
        val elements: List<ClusterAdapter.Item>,
        val progress: Progress.Data? = null,
        val allowDeleteAll: Boolean = false,
    )

    fun delete(
        items: Collection<ClusterAdapter.Item>,
        confirmed: Boolean = false,
        deleteAll: Boolean = false,
    ) = launch {
        log(TAG, INFO) { "delete(items=$items)" }

        if (!confirmed) {
            events.postValue(ClusterEvents.ConfirmDeletion(items, allowDeleteAll = settings.allowDeleteAll.value()))
            return@launch
        }

        if (!upgradeRepo.isPro()) {
            MainDirections.goToUpgradeFragment().navigate()
            return@launch
        }

        val mode: DeduplicatorDeleteTask.TargetMode = when {
            items.singleOrNull() is ClusterAdapter.ClusterItem -> DeduplicatorDeleteTask.TargetMode.Clusters(
                targets = setOf((items.single() as ClusterAdapter.ClusterItem).identifier),
                deleteAll = deleteAll,
            )

            items.singleOrNull() is ClusterAdapter.GroupItem -> DeduplicatorDeleteTask.TargetMode.Groups(
                targets = setOf((items.single() as ClusterAdapter.GroupItem).identifier),
                deleteAll = deleteAll,
            )

            items.all { it is ClusterAdapter.DuplicateItem } -> DeduplicatorDeleteTask.TargetMode.Duplicates(
                targets = items.map { (it as ClusterAdapter.DuplicateItem).identifier }.toSet()
            )

            else -> throw IllegalArgumentException("Unsupported items: $items")
        }

        val task = DeduplicatorDeleteTask(mode = mode)
        taskManager.submit(task)
    }

    fun exclude(items: Collection<ClusterAdapter.Item>) = launch {
        log(TAG, INFO) { "exclude(): $items" }
        val cluster = clusterData.first()

        items
            .filterIsInstance<ClusterHeaderVH.Item>()
            .singleOrNull()
            ?.let {
                deduplicator.exclude(setOf(it.cluster.identifier))
            }

        items
            .filterIsInstance<ClusterAdapter.DuplicateItem>()
            .map { it.path }
            .takeIf { it.isNotEmpty() }
            ?.let { deduplicator.exclude(cluster.identifier, it) }
    }

    fun open(item: ClusterAdapter.DuplicateItem) = launch {
        log(TAG, INFO) { "open(): $item" }
        events.postValue(ClusterEvents.OpenDuplicate(item.duplicate.lookup))
    }

    companion object {
        private val TAG = logTag("Deduplicator", "Cluster", "ViewModel")
    }
}