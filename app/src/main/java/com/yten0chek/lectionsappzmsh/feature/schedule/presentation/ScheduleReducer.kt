package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.datetime.LocalDate

fun ScheduleUiState.startLoading() : ScheduleUiState = copy(isLoading = true, error = null)

fun ScheduleUiState.updateSchedule(response : List<ScheduleDay>) : ScheduleUiState = copy(
    isLoading = false,
    error = null,
    daysSchedule = response,
    selectedDate = when {
        response.any { it.date == selectedDate } -> selectedDate
        response.any { it.date == currentDate } -> currentDate
        else -> response.firstOrNull()?.date ?: currentDate
    }
)

fun ScheduleUiState.endFailLoading(error: Throwable) : ScheduleUiState = copy(isLoading = false, error = error.toString())

fun ScheduleUiState.setError(error: Throwable) : ScheduleUiState = copy(error = error.toString())

fun ScheduleUiState.selectDay(day : LocalDate) : ScheduleUiState = copy(selectedDate = day)

fun ScheduleUiState.updateCurrentDate(day : LocalDate) : ScheduleUiState = copy(currentDate = day)

fun ScheduleUiState.finishLoading() : ScheduleUiState = copy(isLoading = false)

fun ScheduleUiState.updateOngoingEventId(id : String?) : ScheduleUiState = copy(ongoingEventId = id)
