package com.cleanerx.app.common.forensics.csi

import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.CSIProcessor
import com.cleanerx.app.common.forensics.Owner
import com.cleanerx.app.common.pkgs.PkgRepo
import com.cleanerx.app.common.pkgs.isInstalled

interface LocalCSIProcessor : CSIProcessor {

    suspend fun PkgRepo.isInstalled(owner: Owner): Boolean = this.isInstalled(owner.pkgId, owner.userHandle)

    override suspend fun findOwners(areaInfo: AreaInfo): CSIProcessor.Result {
        require(hasJurisdiction(areaInfo.type)) { "Wrong jurisdiction: ${areaInfo.type}" }
        return CSIProcessor.Result()
    }
}