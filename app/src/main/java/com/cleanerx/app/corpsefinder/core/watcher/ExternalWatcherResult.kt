package com.cleanerx.app.corpsefinder.core.watcher

import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.pkgs.Pkg

interface ExternalWatcherResult {
    val pkgId: Pkg.Id

    data class Scan(
        override val pkgId: Pkg.Id,
        val foundItems: Int,
    ) : ExternalWatcherResult

    data class Deletion(
        val appName: CaString?,
        override val pkgId: Pkg.Id,
        val deletedItems: Int,
        val freedSpace: Long,
    ) : ExternalWatcherResult
}