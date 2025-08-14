package com.cleanerx.app.common.forensics

import com.cleanerx.app.common.files.APathLookup

suspend fun FileForensics.identifyArea(lookup: APathLookup<*>) = identifyArea(lookup.lookedUp)