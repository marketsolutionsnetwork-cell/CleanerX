package com.cleanerx.app.common.forensics.csi.dalvik

import com.cleanerx.app.common.forensics.Owner

interface DalvikCheck {

    data class Result(
        val owners: Set<Owner> = emptySet(),
        val hasKnownUnknownOwner: Boolean = false,
    ) {
        fun isEmpty() = owners.isEmpty() && !hasKnownUnknownOwner
    }
}