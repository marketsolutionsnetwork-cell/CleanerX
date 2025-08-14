package com.cleanerx.app.appcleaner.core.scanner

import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.user.UserHandle2

data class InaccessibleCache(
    val identifier: InstallId,
    val isSystemApp: Boolean,
    val itemCount: Int,
    val totalSize: Long,
    val publicSize: Long?,
    val theoreticalPaths: Set<APath>,
) {

    val pkgId: Pkg.Id
        get() = identifier.pkgId

    val userHandle: UserHandle2
        get() = identifier.userHandle

    val privateSize: Long = totalSize - (publicSize ?: 0L)

    val isEmpty: Boolean = totalSize == 0L
}