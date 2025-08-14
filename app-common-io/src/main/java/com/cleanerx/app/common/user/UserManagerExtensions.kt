package com.cleanerx.app.common.user

import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.pkgs.toPkgId


suspend fun UserManager2.ourInstall() = InstallId(
    pkgId = BuildConfigWrap.APPLICATION_ID.toPkgId(),
    userHandle = currentUser().handle
)