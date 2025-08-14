package com.cleanerx.app.appcleaner.core.forensics.filter

import com.cleanerx.app.common.areas.DataArea

data class WhatsAppMapping(
    val location: DataArea.Type,
    val pkg: String,
    val folder1: String,
    val folder2: String
)