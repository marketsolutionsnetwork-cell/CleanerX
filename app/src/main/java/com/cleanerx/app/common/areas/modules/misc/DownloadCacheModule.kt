package com.cleanerx.app.common.areas.modules.misc

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.modules.DataAreaModule
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.local.LocalGateway
import com.cleanerx.app.common.storage.StorageEnvironment
import com.cleanerx.app.common.user.UserManager2
import javax.inject.Inject


@Reusable
class DownloadCacheModule @Inject constructor(
    private val environment: StorageEnvironment,
    private val userManager2: UserManager2,
    private val gatewaySwitch: GatewaySwitch,
) : DataAreaModule {

    override suspend fun firstPass(): Collection<DataArea> {
        val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

        if (!gateway.hasRoot()) {
            log(TAG, INFO) { "LocalGateway has no root, skipping." }
            return emptySet()
        }

        return environment.downloadCacheDirs
            .filter { gateway.canRead(it, mode = LocalGateway.Mode.ROOT) }
            .map {
                DataArea(
                    type = DataArea.Type.DOWNLOAD_CACHE,
                    path = it,
                    userHandle = userManager2.systemUser().handle,
                    flags = if (it == environment.downloadCacheDirs.first()) setOf(DataArea.Flag.PRIMARY) else emptySet()
                )
            }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: DownloadCacheModule): DataAreaModule
    }

    companion object {
        val TAG: String = logTag("DataArea", "Module", "DownloadCache")
    }
}