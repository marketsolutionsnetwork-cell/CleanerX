package com.cleanerx.app.corpsefinder.core

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.forensics.AreaInfo
import com.cleanerx.app.common.forensics.OwnerInfo
import com.cleanerx.app.corpsefinder.core.filter.CorpseFilter
import kotlin.reflect.KClass

data class Corpse(
    val filterType: KClass<out CorpseFilter>,
    val ownerInfo: OwnerInfo,
    val lookup: APathLookup<*>,
    val content: Collection<APathLookup<*>>,
    val isWriteProtected: Boolean = false,
    val riskLevel: RiskLevel = RiskLevel.NORMAL,
) {
    val identifier: CorpseIdentifier
        get() = lookup.lookedUp

    val areaInfo: AreaInfo
        get() = ownerInfo.areaInfo

    val size: Long
        get() = lookup.size + content.sumOf { it.size }

    override fun toString(): String =
        "Corpse(identifier=$identifier, type=${areaInfo.type}, owners=${ownerInfo.owners}, size=$size)"
}