package com.cleanerx.app.common.adb.service

import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.sharedresource.runSessionAction


@Suppress("UNCHECKED_CAST")
suspend fun <R, T> AdbServiceClient.runModuleAction(
    moduleClass: Class<out R>,
    action: suspend (R) -> T
): T = runSessionAction { session ->
    if (Bugs.isTrace) {
        log(AdbServiceClient.TAG, VERBOSE) { "runModuleAction(moduleClass=$moduleClass, action=$action)" }
    }
    val module = session.clientModules.single { moduleClass.isInstance(it) } as R
    return@runSessionAction action(module)
}