package com.cleanerx.app.analyzer.core.device

import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.storage.StorageId

data class DeviceStorage(
    val id: StorageId,
    val label: CaString,
    val type: Type,
    val hardware: Hardware,
    val spaceCapacity: Long,
    val spaceFree: Long,
    val setupIncomplete: Boolean
) {
    val spaceUsed: Long
        get() = spaceCapacity - spaceFree

    enum class Type {
        PRIMARY,
        SECONDARY,
        PORTABLE,
        ;
    }

    enum class Hardware {
        BUILT_IN,
        SDCARD,
        USB,
        ;
    }

}


