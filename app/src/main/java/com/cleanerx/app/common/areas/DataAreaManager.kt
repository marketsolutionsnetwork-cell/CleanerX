package com.cleanerx.app.common.areas

import com.cleanerx.app.common.areas.modules.DataAreaFactory
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.flow.setupCommonEventHandlers
import com.cleanerx.app.common.rngString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class DataAreaManager @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    private val areaFactory: DataAreaFactory,
) {

    private val refreshTrigger = MutableStateFlow(rngString)
    private val _internalStateCache = MutableStateFlow<State?>(null)
    val latestState: Flow<State?> = _internalStateCache

    val state: Flow<State> = refreshTrigger
        .mapLatest {
            State(
                areas = areaFactory.build().toSet(),
            )
        }
        .onEach { _internalStateCache.value = it }
        .setupCommonEventHandlers(TAG) { "state" }
        .shareIn(appScope, SharingStarted.Lazily, 1)

    suspend fun reload() {
        log(TAG, WARN) { "reload()" }
        if (_internalStateCache.value == null) {
            appScope.launch { state.first() }
        } else {
            refreshTrigger.value = rngString
        }
    }

    data class State(
        val areas: Set<DataArea>,
    )

    companion object {
        val TAG: String = logTag("DataArea", "Manager")
    }
}