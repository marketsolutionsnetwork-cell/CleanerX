package com.cleanerx.app.analyzer.ui.storage.apps

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.analyzer.core.Analyzer
import com.cleanerx.app.analyzer.core.device.DeviceStorage
import com.cleanerx.app.analyzer.core.storage.categories.AppCategory
import com.cleanerx.app.analyzer.ui.storage.storage.StorageContentFragmentArgs
import com.cleanerx.app.appcontrol.core.*
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class AppsViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    analyzer: Analyzer,
) : ViewModel3(dispatcherProvider) {

    private val navArgs by handle.navArgs<StorageContentFragmentArgs>()
    private val targetStorageId = navArgs.storageId

    init {
        // Handle process death+restore
        analyzer.data
            .filter { it.findAppCategory() == null }
            .take(1)
            .onEach {
                log(TAG, WARN) { "Can't find app category for $targetStorageId" }
                popNavStack()
            }
            .launchInViewModel()
    }

    private fun Analyzer.Data.findAppCategory(): AppCategory? {
        return categories[targetStorageId]?.filterIsInstance<AppCategory>()?.singleOrNull()
    }

    val state = combine(
        // Handle process death+restore
        analyzer.data.filter { it.findAppCategory() != null },
        analyzer.progress,
    ) { data, progress ->
        val storage = data.storages.single { it.id == targetStorageId }
        val category = data.findAppCategory()!!

        State(
            storage = storage,
            apps = category.pkgStats
                .map { (installId, pkgStat) ->
                    AppsItemVH.Item(
                        appCategory = category,
                        pkgStat = pkgStat,
                        onItemClicked = {
                            AppsFragmentDirections.actionAppsFragmentToAppDetailsFragment(
                                storageId = storage.id,
                                installId = installId,
                            ).navigate()
                        }
                    )
                }
                .sortedByDescending { it.pkgStat.totalSize },
            progress = progress,
        )
    }.asLiveData2()

    data class State(
        val storage: DeviceStorage,
        val apps: List<AppsItemVH.Item>?,
        val progress: Progress.Data?,
    )

    companion object {
        private val TAG = logTag("Analyzer", "Content", "Apps", "ViewModel")
    }
}