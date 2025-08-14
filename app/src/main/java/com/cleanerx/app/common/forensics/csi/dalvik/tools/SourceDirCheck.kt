package com.cleanerx.app.common.forensics.csi.dalvik.tools

import dagger.Reusable
import com.cleanerx.app.common.files.local.LocalPath
import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.Owner
import com.cleanerx.app.common.forensics.csi.dalvik.DalvikCheck
import com.cleanerx.app.common.pkgs.PkgRepo
import com.cleanerx.app.common.pkgs.current
import com.cleanerx.app.common.pkgs.features.SourceAvailable
import javax.inject.Inject

@Reusable
class SourceDirCheck @Inject constructor(
    private val pkgRepo: PkgRepo,
) : DalvikCheck {

    suspend fun check(areaInfo: AreaInfo, candidates: Collection<LocalPath>): DalvikCheck.Result {
        val ownerPkg = pkgRepo.current()
            .filterIsInstance<SourceAvailable>()
            .filter { it.sourceDir != null }
            .firstOrNull { pkg -> candidates.any { it.path == pkg.sourceDir?.path } }

        return DalvikCheck.Result(
            owners = setOfNotNull(ownerPkg?.id?.let { Owner(it, areaInfo.userHandle) })
        )
    }
}