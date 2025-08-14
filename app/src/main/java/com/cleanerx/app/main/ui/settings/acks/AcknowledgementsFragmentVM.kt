package com.cleanerx.app.main.ui.settings.acks

import dagger.assisted.AssistedInject
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3

class AcknowledgementsFragmentVM @AssistedInject constructor(
    dispatcherProvider: DispatcherProvider
) : ViewModel3(dispatcherProvider) {

    companion object {
        private val TAG = logTag("Settings", "Acknowledgements", "ViewModel")
    }
}