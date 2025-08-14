package com.cleanerx.app.deduplicator.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.deduplicator.core.Deduplicator
import com.cleanerx.app.deduplicator.core.DeduplicatorSettings
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject


@HiltViewModel
class DeduplicatorSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    upgradeRepo: UpgradeRepo,
    deduplicator: Deduplicator,
    private val settings: DeduplicatorSettings,
) : ViewModel3(dispatcherProvider) {

    val state = combine(
        deduplicator.state,
        upgradeRepo.upgradeInfo.map { it.isPro },
        settings.scanPaths.flow,
    ) { state, isPro, scanPaths ->
        State(
            isPro = isPro,
            state = state,
            scanPaths = scanPaths.paths.sortedBy { it.path }
        )
    }.asLiveData2()

    data class State(
        val state: Deduplicator.State,
        val isPro: Boolean,
        val scanPaths: List<APath>,
    )

    fun resetScanPaths() = launch {
        log(TAG) { "resetScanPaths()" }
        settings.scanPaths.value(DeduplicatorSettings.ScanPaths())
    }

    companion object {
        private val TAG = logTag("Settings", "Deduplicator", "ViewModel")
    }
}