package com.cleanerx.app.common.debug.logviewer.ui

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.debug.logviewer.core.LogViewLogger
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import java.util.LinkedList
import javax.inject.Inject

@HiltViewModel
class LogViewViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val logViewLogger: LogViewLogger,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    private val currentLog = LinkedList<LogViewerAdapter.LogViewerRow.Item>()

    val log = logViewLogger.lines
        .map {
            currentLog.add(LogViewerAdapter.LogViewerRow.Item(it))
            if (currentLog.size > 50) currentLog.removeFirst()
            currentLog
        }
        .throttleLatest(500)
        .onStart {
            currentLog.clear()
            Logging.install(logViewLogger)
        }
        .onCompletion { Logging.remove(logViewLogger) }
        .asLiveData2()

    companion object {
        private val TAG = logTag("LogView", "ViewModel")
    }
}