package com.cleanerx.app.scheduler.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import javax.inject.Inject

@HiltViewModel
class SchedulerSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
) : ViewModel3(dispatcherProvider) {

    companion object {
        private val TAG = logTag("Scheduler", "Settings", "ViewModel")
    }
}