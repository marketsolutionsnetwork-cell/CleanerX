package com.cleanerx.app.stats.ui.reports

sealed interface ReportsEvent {
    data class ShowError(val msg: String) : ReportsEvent
}