package com.yten0chek.lectionsappzmsh.feature.schedule.domain.model

import kotlinx.datetime.LocalDate

data class ScheduleDay(
    val date : LocalDate,
    val events : List<Event>,
)