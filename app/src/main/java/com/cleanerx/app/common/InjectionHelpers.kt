package com.cleanerx.app.common

import android.app.Service
import dagger.hilt.internal.GeneratedComponentManager
import com.cleanerx.app.App

fun Service.isValidAndroidEntryPoint(): Boolean {
    return application is GeneratedComponentManager<*> || application is App
}