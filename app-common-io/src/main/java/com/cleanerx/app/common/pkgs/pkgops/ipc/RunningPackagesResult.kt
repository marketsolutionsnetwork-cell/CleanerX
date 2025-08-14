package com.cleanerx.app.common.pkgs.pkgops.ipc

import android.os.Parcelable
import com.cleanerx.app.common.pkgs.features.InstallId
import kotlinx.parcelize.Parcelize

@Parcelize
data class RunningPackagesResult(
    val pkgs: Set<InstallId>,
) : Parcelable