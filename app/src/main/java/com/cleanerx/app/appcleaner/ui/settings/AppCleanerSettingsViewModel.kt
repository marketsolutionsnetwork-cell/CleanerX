package com.cleanerx.app.appcleaner.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.appcleaner.core.AppCleaner
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import javax.inject.Inject

@HiltViewModel
class AppCleanerSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    appCleaner: AppCleaner,
) : ViewModel3(dispatcherProvider) {

    val state = appCleaner.state.asLiveData2()

    companion object {
        private val TAG = logTag("Settings", "AppCleaner", "ViewModel")
    }
}