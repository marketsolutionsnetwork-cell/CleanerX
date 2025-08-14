package com.cleanerx.app.common.previews

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.SingleLiveEvent
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.previews.item.PreviewItem
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class PreviewViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    private val args = PreviewFragmentArgs.fromSavedStateHandle(handle)
    private val options = args.options
    private val currentPosition = MutableStateFlow(options.position)

    val events = SingleLiveEvent<PreviewEvents>()

    val state = combine(
        currentPosition,
        flowOf(options.paths)
    ) { pos, paths ->
        State(
            position = pos,
            previews = paths.map { PreviewItem(it) }
        )
    }
        .onStart { emit(State(progress = Progress.Data())) }
        .asLiveData2()

    data class State(
        val position: Int = 0,
        val previews: List<PreviewItem>? = null,
        val progress: Progress.Data? = null,
    ) {
        val preview: PreviewItem?
            get() = previews
                ?.takeIf { it.isNotEmpty() }
                ?.let { it[position] }
    }

    fun next() {
        currentPosition.value = (currentPosition.value + 1) % options.paths.size
    }

    fun previous() {
        currentPosition.value = (currentPosition.value - 1 + options.paths.size) % options.paths.size
    }

    fun onNewPage(position: Int) {
        currentPosition.value = position
    }

    companion object {
        private val TAG = logTag("Preview", "ViewModel")
    }
}