package com.cleanerx.app.common.clutter.dynamic.modules

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.clutter.MarkerSource
import com.cleanerx.app.common.clutter.dynamic.NestedPackageMatcher
import javax.inject.Inject

@Reusable
class TencentEncryptedLogsMarkerMatcher @Inject constructor() : NestedPackageMatcher(
    DataArea.Type.SDCARD,
    listOf("tencent", "wns", "EncryptLogs"),
    setOf(".nomedia")
) {
    override fun toString(): String = "TencentMsflogsMarkerMatcher"

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun source(source: TencentEncryptedLogsMarkerMatcher): MarkerSource
    }
}