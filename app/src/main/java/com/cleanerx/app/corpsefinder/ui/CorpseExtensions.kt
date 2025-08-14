package com.cleanerx.app.corpsefinder.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.cleanerx.app.R
import com.cleanerx.app.corpsefinder.core.filter.AppAsecFileCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.AppLibCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.AppSourceCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.AppSourcePrivateCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.CorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.DalvikCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.PrivateDataCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.PublicDataCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.PublicMediaCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.PublicObbCorpseFilter
import com.cleanerx.app.corpsefinder.core.filter.SdcardCorpseFilter
import kotlin.reflect.KClass

@get:StringRes
val <T : CorpseFilter> KClass<T>.labelRes: Int
    get() = when (this) {
        SdcardCorpseFilter::class -> R.string.corpsefinder_filter_sdcard_label
        PublicMediaCorpseFilter::class -> R.string.corpsefinder_filter_publicmedia_label
        PublicDataCorpseFilter::class -> R.string.corpsefinder_filter_publicdata_label
        PublicObbCorpseFilter::class -> R.string.corpsefinder_filter_publicobb_label
        PrivateDataCorpseFilter::class -> R.string.corpsefinder_filter_privatedata_label
        DalvikCorpseFilter::class -> R.string.corpsefinder_filter_dalvik_label
        AppLibCorpseFilter::class -> R.string.corpsefinder_filter_applib_label
        AppSourceCorpseFilter::class -> R.string.corpsefinder_filter_appsource_label
        AppSourcePrivateCorpseFilter::class -> R.string.corpsefinder_filter_appsource_private_label
        AppAsecFileCorpseFilter::class -> R.string.corpsefinder_filter_appasec_label
        else -> com.cleanerx.app.common.R.string.general_todo_msg
    }

@get:DrawableRes
val <T : CorpseFilter> KClass<T>.iconRes: Int
    get() = when (this) {
        SdcardCorpseFilter::class -> R.drawable.ic_sd_storage
        PublicMediaCorpseFilter::class -> R.drawable.ic_sd_storage
        PublicDataCorpseFilter::class -> R.drawable.ic_sd_storage
        PublicObbCorpseFilter::class -> R.drawable.ic_game_controller_24
        PrivateDataCorpseFilter::class -> R.drawable.ic_incognito_circle_24
        DalvikCorpseFilter::class -> R.drawable.ic_turbine_24
        AppLibCorpseFilter::class -> com.cleanerx.app.common.io.R.drawable.ic_baseline_local_library_24
        AppSourceCorpseFilter::class -> R.drawable.ic_app_extra_24
        AppSourcePrivateCorpseFilter::class -> R.drawable.ic_folder_key_24
        AppAsecFileCorpseFilter::class -> R.drawable.ic_folder_key_24
        else -> R.drawable.ghost
    }