package com.cleanerx.app.stats.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.stats.core.StatsRepo
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class StatsSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val statsRepo: StatsRepo,
) : ViewModel3(dispatcherProvider) {

    val state = statsRepo.state.map {
        State(
            reportsCount = it.reportsCount
        )
    }.asLiveData2()

    fun resetAll() = launch {
        log(TAG) { "resetAll()" }
        statsRepo.resetAll()
    }

    data class State(
        val reportsCount: Int,
    )

    companion object {
        private val TAG = logTag("Settings", "Stats", "ViewModel")
    }
}