package com.cleanerx.app.appcontrol.core.toggle

import dagger.Reusable
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.sharedresource.HasSharedResource
import com.cleanerx.app.common.sharedresource.SharedResource
import com.cleanerx.app.common.sharedresource.adoptChildResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus
import javax.inject.Inject

@Reusable
class ComponentToggler @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
    private val pkgOps: PkgOps,
) : HasSharedResource<Any> {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope + dispatcherProvider.IO)

    suspend fun changePackageState(installId: InstallId, enabled: Boolean) {
        log(TAG, INFO) { "changePackageState($installId,$enabled)" }
        adoptChildResource(pkgOps)
        pkgOps.changePackageState(installId.pkgId, enabled)
    }

    companion object {
        private val TAG = logTag("AppControl", "ComponentToggler")
    }
}