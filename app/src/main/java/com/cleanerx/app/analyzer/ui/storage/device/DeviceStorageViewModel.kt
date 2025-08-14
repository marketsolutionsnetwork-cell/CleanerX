package com.cleanerx.app.analyzer.ui.storage.device

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.analyzer.core.Analyzer
import com.cleanerx.app.analyzer.core.device.DeviceStorageScanTask
import com.cleanerx.app.appcontrol.core.*
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class DeviceStorageViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val analyzer: Analyzer,
) : ViewModel3(dispatcherProvider) {

    init {
        analyzer.data
            .take(1)
            .filter { it.storages.isEmpty() }
            .onEach { analyzer.submit(DeviceStorageScanTask()) }
            .launchInViewModel()
    }


    val state = combine(
        analyzer.data,
        analyzer.progress,
    ) { data, progress ->

        State(
            storages = data.storages.map { storage ->
                DeviceStorageItemVH.Item(
                    storage = storage,
                    onItemClicked = {
                        if (storage.setupIncomplete) {
                            DeviceStorageFragmentDirections.goToSetup().navigate()
                        } else {
                            DeviceStorageFragmentDirections.actionDeviceStorageFragmentToStorageFragment(
                                it.storage.id
                            ).navigate()
                        }
                    }
                )
            },
            progress = progress,
        )
    }.asLiveData2()

    fun refresh() = launch {
        log(TAG) { "refresh()" }
        analyzer.submit(DeviceStorageScanTask())
    }

    data class State(
        val storages: List<DeviceStorageItemVH.Item>?,
        val progress: Progress.Data?,
    )

    companion object {
        private val TAG = logTag("Analyzer", "Storage", "ViewModel")
    }
}