package com.cleanerx.app.common.adb

import com.cleanerx.app.common.adb.service.AdbServiceClient
import com.cleanerx.app.common.adb.shizuku.ShizukuManager
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.Pkg
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdbManager @Inject constructor(
    private val shizukuManager: ShizukuManager,
    val serviceClient: AdbServiceClient,
) {

    suspend fun managerIds(): Set<Pkg.Id> = shizukuManager.managerIds()

    val useAdb = shizukuManager.useShizuku

    companion object {
        private val TAG = logTag("ADB", "Manager")
    }
}