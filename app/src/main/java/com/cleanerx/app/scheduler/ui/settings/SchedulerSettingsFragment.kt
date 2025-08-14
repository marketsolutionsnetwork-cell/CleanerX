package com.cleanerx.app.scheduler.ui.settings

import androidx.annotation.Keep
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.uix.PreferenceFragment2
import com.cleanerx.app.scheduler.core.SchedulerSettings
import javax.inject.Inject

@Keep
@AndroidEntryPoint
class SchedulerSettingsFragment : PreferenceFragment2() {

    private val vm: SchedulerSettingsViewModel by viewModels()

    @Inject lateinit var _settings: SchedulerSettings

    override val settings: SchedulerSettings by lazy { _settings }
    override val preferenceFile: Int = R.xml.preferences_scheduler

}