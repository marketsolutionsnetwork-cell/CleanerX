package com.cleanerx.app.common.forensics.csi

import com.cleanerx.app.common.clutter.Marker
import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.Owner


fun Marker.Match.toOwners(areaInfo: AreaInfo) = this.packageNames.map {
    Owner(
        pkgId = it,
        flags = flags,
        userHandle = areaInfo.userHandle,
    )
}