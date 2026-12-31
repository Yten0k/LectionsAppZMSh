package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.core.presentation.base.BaseUiState
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.datetime.LocalDate


data class ScheduleUiState (
    val daysSchedule : List<ScheduleDay> = emptyList(),
    val currentDate: LocalDate,
    val selectedDate : LocalDate,
    val ongoingEventId: String? = null,
    val isLoading : Boolean = false,
    val error : String? = null,
) : BaseUiState