package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.core.presentation.base.BaseUiAction
import kotlinx.datetime.LocalDate

sealed interface ScheduleUiAction : BaseUiAction {
    data class UiSelectEventAction(val id : String) : ScheduleUiAction
    data class UiSelectDayAction(val day : LocalDate) : ScheduleUiAction
    data object UiNextDayAction : ScheduleUiAction
    data object UiPreviousDayAction : ScheduleUiAction
    data object UiRefreshAction : ScheduleUiAction
}