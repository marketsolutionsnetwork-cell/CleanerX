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
class SamsungTrashDynamicMarker @Inject constructor() : NestedPackageMatcher(
    DataArea.Type.SDCARD,
    listOf("Android", ".Trash"),
    setOf(".nomedia")
) {
    override fun toString(): String = "SamsungTrashDynamicMarker"

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun source(source: SamsungTrashDynamicMarker): MarkerSource
    }
}