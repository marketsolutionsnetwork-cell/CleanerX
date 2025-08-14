package com.cleanerx.app.common.preferences

import com.cleanerx.app.common.ca.CaString

interface EnumPreference<T : Enum<T>> {
    val label: CaString
}