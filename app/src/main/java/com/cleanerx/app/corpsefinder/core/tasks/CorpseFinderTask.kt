package com.cleanerx.app.corpsefinder.core.tasks

import com.cleanerx.app.main.core.SDMTool

sealed interface CorpseFinderTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.CORPSEFINDER

    sealed interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.CORPSEFINDER
    }
}

