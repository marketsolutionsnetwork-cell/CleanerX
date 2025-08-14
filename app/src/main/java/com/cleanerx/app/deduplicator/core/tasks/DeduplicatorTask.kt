package com.cleanerx.app.deduplicator.core.tasks

import com.cleanerx.app.main.core.SDMTool

sealed interface DeduplicatorTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.DEDUPLICATOR

    sealed interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.DEDUPLICATOR
    }
}

