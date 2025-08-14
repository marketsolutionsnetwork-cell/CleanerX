package com.cleanerx.app.common.forensics.csi.source

import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.Owner

interface AppSourceCheck {

    suspend fun process(areaInfo: AreaInfo): Result


    data class Result(
        val owners: Set<Owner> = emptySet(),
        val hasKnownUnknownOwner: Boolean = false,
    )
}