package com.cleanerx.app.common.forensics.csi.dalvik.tools

import dagger.Reusable
import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.Owner
import com.cleanerx.app.common.forensics.csi.dalvik.DalvikCheck
import com.cleanerx.app.common.pkgs.PkgRepo
import com.cleanerx.app.common.pkgs.isInstalled
import com.cleanerx.app.common.pkgs.toPkgId
import javax.inject.Inject

@Reusable
class DirNameCheck @Inject constructor(
    private val pkgRepo: PkgRepo,
) : DalvikCheck {

    suspend fun process(areaInfo: AreaInfo): DalvikCheck.Result {
        val potPkg = areaInfo.prefixFreeSegments.first().toPkgId()
        return if (pkgRepo.isInstalled(potPkg, areaInfo.userHandle)) {
            DalvikCheck.Result(setOf(Owner(potPkg, areaInfo.userHandle)))
        } else {
            return DalvikCheck.Result()
        }
    }
}