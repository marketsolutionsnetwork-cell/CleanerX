package com.cleanerx.app.common.theming

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.R
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.preferences.EnumPreference

@JsonClass(generateAdapter = false)
enum class ThemeStyle(override val label: CaString) : EnumPreference<ThemeStyle> {
    @Json(name = "DEFAULT") DEFAULT(R.string.ui_theme_style_default_label.toCaString()),
    @Json(name = "MATERIAL_YOU") MATERIAL_YOU(R.string.ui_theme_style_materialyou_label.toCaString()),
    ;
}