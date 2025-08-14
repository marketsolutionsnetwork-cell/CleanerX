package com.cleanerx.app.systemcleaner.core.tasks

import com.cleanerx.app.main.core.SDMTool

sealed interface SystemCleanerTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.SYSTEMCLEANER


    sealed interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.SYSTEMCLEANER
    }
}

