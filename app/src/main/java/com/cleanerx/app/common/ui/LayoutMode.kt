package com.cleanerx.app.common.ui

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = false)
enum class LayoutMode {
    LINEAR,
    GRID,
    ;
}