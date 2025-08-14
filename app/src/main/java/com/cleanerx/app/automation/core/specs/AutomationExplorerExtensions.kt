package com.cleanerx.app.automation.core.specs

import android.content.res.Resources
import com.cleanerx.app.common.locale.toList


fun AutomationExplorer.Context.getLocales() = Resources.getSystem().configuration.locales.toList()