package com.cleanerx.app.common.pkgs.features

import android.os.Parcelable
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.user.UserHandle2
import kotlinx.parcelize.Parcelize

@Parcelize
data class InstallId(
    val pkgId: Pkg.Id,
    val userHandle: UserHandle2,
) : Parcelable