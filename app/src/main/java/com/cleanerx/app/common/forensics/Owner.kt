package com.cleanerx.app.common.forensics

import android.os.Parcelable
import com.cleanerx.app.common.clutter.Marker
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.user.UserHandle2
import kotlinx.parcelize.Parcelize

@Parcelize
data class Owner(
    val pkgId: Pkg.Id,
    val userHandle: UserHandle2,
    val flags: Set<Marker.Flag> = emptySet(),
) : Parcelable {

    val installId: InstallId
        get() = InstallId(pkgId, userHandle)

    fun hasFlag(flag: Marker.Flag): Boolean = flags.contains(flag)

}