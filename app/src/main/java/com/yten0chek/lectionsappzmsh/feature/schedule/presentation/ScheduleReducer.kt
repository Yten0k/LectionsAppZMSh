package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.datetime.LocalDate

fun ScheduleUiState.startLoading() : ScheduleUiState = copy(isLoading = true, error = null)

fun ScheduleUiState.endSuccessLoading(response : List<ScheduleDay>) : ScheduleUiState = copy(
    isLoading = false,
    error = null,
    daysSchedule = response,
)

fun ScheduleUiState.endFailLoading(error: Throwable) : ScheduleUiState = copy(isLoading = false, error = error.toString())

fun ScheduleUiState.selectDay(day : LocalDate) : ScheduleUiState = copy(selectedDate = day)

fun ScheduleUiState.updateCurrentDate(day : LocalDate) : ScheduleUiState = copy(currentDate = day)

fun ScheduleUiState.finishLoading() : ScheduleUiState = copy(isLoading = false)

fun ScheduleUiState.updateOngoingEventId(id : String?) : ScheduleUiState = copy(ongoingEventId = id)
