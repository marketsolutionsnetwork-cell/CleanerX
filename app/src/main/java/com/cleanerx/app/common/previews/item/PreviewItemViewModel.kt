package com.cleanerx.app.common.previews.item

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.lookup
import com.cleanerx.app.common.previews.PreviewEvents
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class PreviewItemViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val gatewaySwitch: GatewaySwitch,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    private val args = PreviewItemFragmentArgs.fromSavedStateHandle(handle)

    val events = SingleLiveEvent<PreviewEvents>()

    val state = flowOf(args.item)
        .map { item ->
            State(
                lookup = item.path.lookup(gatewaySwitch)
            )
        }
        .onStart { emit(State(progress = Progress.Data())) }
        .asLiveData2()

    data class State(
        val lookup: APathLookup<*>? = null,
        val progress: Progress.Data? = null,
    )


    companion object {
        private val TAG = logTag("Preview", "Item", "ViewModel")
    }
}