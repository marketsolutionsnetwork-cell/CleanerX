package com.cleanerx.app.appcontrol.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.appcontrol.core.AppControlSettings
import com.cleanerx.app.appcontrol.core.FilterSettings
import com.cleanerx.app.appcontrol.core.SortSettings
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class AppControlSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    appControl: AppControl,
    upgradeRepo: UpgradeRepo,
    private val settings: AppControlSettings,
) : ViewModel3(dispatcherProvider) {

    init {
        settings.moduleSizingEnabled.flow
            .onEach { enabled ->
                if (!enabled && settings.listSort.value().mode == SortSettings.Mode.SIZE) {
                    settings.listSort.value(SortSettings())
                }
            }
            .launchInViewModel()
        settings.moduleActivityEnabled.flow
            .onEach { enabled ->
                val curFilter = settings.listFilter.value()
                if (!enabled && curFilter.tags.contains(FilterSettings.Tag.ACTIVE)) {
                    settings.listFilter.value(
                        curFilter.copy(tags = curFilter.tags - FilterSettings.Tag.ACTIVE)
                    )
                }
            }
            .launchInViewModel()
    }

    val state = combine(
        appControl.state,
        upgradeRepo.upgradeInfo.map { it.isPro },
    ) { state, isPro ->
        State(
            state = state,
            isPro = isPro,
        )
    }.asLiveData2()

    data class State(
        val state: AppControl.State,
        val isPro: Boolean,
    )

    companion object {
        private val TAG = logTag("Settings", "AppControl", "ViewModel")
    }
}