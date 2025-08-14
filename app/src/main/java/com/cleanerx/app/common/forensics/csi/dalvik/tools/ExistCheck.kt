package com.cleanerx.app.common.forensics.csi.dalvik.tools

import dagger.Reusable
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.exists
import com.cleanerx.app.common.files.local.LocalPath
import com.cleanerx.app.common.forensics.csi.dalvik.DalvikCheck
import javax.inject.Inject

@Reusable
class ExistCheck @Inject constructor(
    private val gatewaySwitch: GatewaySwitch
) : DalvikCheck {

    suspend fun check(candidates: Collection<LocalPath>): DalvikCheck.Result {
        return DalvikCheck.Result(
            hasKnownUnknownOwner = candidates.any {
                it.exists(gatewaySwitch)
            }
        )
    }
}