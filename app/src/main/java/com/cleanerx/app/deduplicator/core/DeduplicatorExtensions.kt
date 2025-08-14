package com.cleanerx.app.deduplicator.core

val Deduplicator.Data?.hasData: Boolean
    get() = this?.clusters?.isNotEmpty() ?: false
