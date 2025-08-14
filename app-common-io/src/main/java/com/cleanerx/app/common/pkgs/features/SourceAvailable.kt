package com.cleanerx.app.common.pkgs.features

import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.local.LocalPath

interface SourceAvailable : Installed {

    val sourceDir: APath?
        get() = applicationInfo?.sourceDir?.let { LocalPath.build(it) }

    val splitSources: Set<APath>?
        get() = applicationInfo?.splitSourceDirs?.map { LocalPath.build(it) }?.toSet()

}