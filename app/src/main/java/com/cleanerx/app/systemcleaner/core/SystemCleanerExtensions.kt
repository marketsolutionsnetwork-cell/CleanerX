package com.cleanerx.app.systemcleaner.core

val SystemCleaner.Data?.hasData: Boolean
    get() = this?.filterContents?.isNotEmpty() ?: false