package com.cleanerx.app.corpsefinder.ui.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.toggleSelfComponent
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.UpgradeRepo
import com.cleanerx.app.corpsefinder.core.CorpseFinder
import com.cleanerx.app.corpsefinder.core.CorpseFinderSettings
import com.cleanerx.app.corpsefinder.core.watcher.UninstallWatcherReceiver
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class CorpseFinderSettingsViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val packageManager: PackageManager,
    dispatcherProvider: DispatcherProvider,
    settings: CorpseFinderSettings,
    upgradeRepo: UpgradeRepo,
    corpseFinder: CorpseFinder,
) : ViewModel3(dispatcherProvider) {

    init {
        settings.isWatcherEnabled.flow
            .drop(1)
            .onEach { enabled ->
                packageManager.toggleSelfComponent(
                    ComponentName(context, UninstallWatcherReceiver::class.java),
                    enabled
                )
                log(TAG, INFO) { "New uninstall watcher state: enabled=$enabled" }
            }
            .launchInViewModel()
    }

    val state = combine(
        corpseFinder.state,
        upgradeRepo.upgradeInfo.map { it.isPro },
        settings.isWatcherEnabled.flow,
    ) { state, isPro, isWatcherEnabled ->
        State(
            isPro = isPro,
            isWatcherEnabled = isWatcherEnabled,
            state = state,
        )
    }.asLiveData2()

    data class State(
        val state: CorpseFinder.State,
        val isPro: Boolean,
        val isWatcherEnabled: Boolean,
    )

    companion object {
        private val TAG = logTag("Settings", "CorpseFinder", "ViewModel")
    }
}