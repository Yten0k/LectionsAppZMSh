package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.core.presentation.base.BaseViewModel
import com.yten0chek.lectionsappzmsh.core.presentation.launch
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.repository.ScheduleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime

class ScheduleViewModel(
    private val repository: ScheduleRepository
) : BaseViewModel<ScheduleUiState, ScheduleUiAction>() {

    private var refreshJob: Job? = null
    private var observeScheduleJob: Job? = null

    init {
        refresh()
        observeEvent()
    }

    private fun observeSchedule() {
        if(observeScheduleJob?.isActive == true) return

        observeScheduleJob = launch(onError = { e ->
            mutableState.update { it.setError(e) }
        }) {
            repository.getSchedule().collect { days ->
                mutableState.update { state ->
                    state.updateSchedule(days)
                }
            }
        }
    }

    private fun observeEvent() {
        launch(onError = { e ->
            mutableState.update { it.endFailLoading(e) }
        }) {
            while (isActive) {
                updateTime()
                delay(1.minutes)
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun updateTime() {
        val now = Clock.System.now()
            .toLocalDateTime(TimeZone.of("Asia/Yekaterinburg"))

        mutableState.update { state ->
            state.updateCurrentDate(now.date)
                .updateOngoingEventId(
                    state.daysSchedule.getOngoingEventId(now)
                )
        }
    }

    @OptIn(ExperimentalTime::class)
    override fun getInitialUiState(): ScheduleUiState {
        val day = Clock.System.todayIn(TimeZone.currentSystemDefault())
        return ScheduleUiState(
            currentDate = day,
            selectedDate = day,
        )
    }

    override fun onAction(action: ScheduleUiAction) {
        when (action) {
            is ScheduleUiAction.UiSelectEventAction -> selectEvent(action.id)
            is ScheduleUiAction.UiSelectDayAction -> selectDay(action.day)
            ScheduleUiAction.UiRefreshAction -> refresh()
            ScheduleUiAction.UiNextDayAction -> changeDayByOffset(1)
            ScheduleUiAction.UiPreviousDayAction -> changeDayByOffset(-1)
        }
    }

    private fun refresh() {
        if(refreshJob?.isActive == true) return

        observeSchedule()

        mutableState.update { it.startLoading() }

        launch(onError = { error ->
            mutableState.update { it.endFailLoading(error) }
        }) {
            repository.updateSchedule()
            mutableState.update { it.finishLoading() }
        }
    }

    private fun selectDay(day: LocalDate) {
        mutableState.update { it.selectDay(day) }
    }

    private fun selectEvent(event: String) {
    }

    private fun changeDayByOffset(moveTo: Int) {
        mutableState.update { state ->
            val index = state.daysSchedule.indexOfFirst {
                it.date == state.selectedDate
            }

            if (index == -1) return@update state

            val newDay = state.daysSchedule.getOrNull(index + moveTo)
                ?: return@update state

            state.selectDay(newDay.date)
        }
    }


}