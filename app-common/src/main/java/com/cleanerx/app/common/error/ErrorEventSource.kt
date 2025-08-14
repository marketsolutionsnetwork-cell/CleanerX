package com.cleanerx.app.common.error

import com.cleanerx.app.common.SingleLiveEvent

interface ErrorEventSource {
    val errorEvents: SingleLiveEvent<Throwable>
}