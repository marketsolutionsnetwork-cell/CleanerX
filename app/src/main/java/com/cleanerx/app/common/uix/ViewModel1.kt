package com.cleanerx.app.common.uix

import androidx.annotation.CallSuper
import androidx.lifecycle.ViewModel
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag

abstract class ViewModel1 : ViewModel() {
    internal val _tag: String = logTag("ViewModel", javaClass.simpleName, "${this.hashCode()}")

    init {
        log(_tag) { "Initialized" }
    }

    @CallSuper
    override fun onCleared() {
        log(_tag) { "onCleared()" }
        super.onCleared()
    }
}