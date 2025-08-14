package com.cleanerx.app.systemcleaner.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.systemcleaner.core.SystemCleaner
import com.cleanerx.app.systemcleaner.core.SystemCleanerSettings
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class SystemCleanerSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    upgradeRepo: UpgradeRepo,
    systemCleaner: SystemCleaner,
    private val settings: SystemCleanerSettings,
) : ViewModel3(dispatcherProvider) {

    val state = combine(
        systemCleaner.state,
        upgradeRepo.upgradeInfo.map { it.isPro }
    ) { state, isPro ->
        State(
            areSystemFilterAvailable = state.areSystemFilterAvailable,
            isPro = isPro,
        )
    }.asLiveData2()

    val screenshotsAge = settings.filterScreenshotsAge.flow.asLiveData2()

    data class State(
        val areSystemFilterAvailable: Boolean,
        val isPro: Boolean
    )


    companion object {
        private val TAG = logTag("Settings", "SystemCleaner", "ViewModel")
    }
}