package com.cleanerx.app.corpsefinder.core

val CorpseFinder.Data?.hasData: Boolean
    get() = this?.corpses?.isNotEmpty() ?: false