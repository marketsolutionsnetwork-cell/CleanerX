package com.cleanerx.app.common.theming

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.R
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.preferences.EnumPreference

@JsonClass(generateAdapter = false)
enum class ThemeMode(override val label: CaString) : EnumPreference<ThemeMode> {
    @Json(name = "SYSTEM") SYSTEM(R.string.ui_theme_mode_system_label.toCaString()),
    @Json(name = "DARK") DARK(R.string.ui_theme_mode_dark_label.toCaString()),
    @Json(name = "LIGHT") LIGHT(R.string.ui_theme_mode_light_label.toCaString()),
    ;
}

