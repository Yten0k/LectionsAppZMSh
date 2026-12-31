package com.yten0chek.lectionsappzmsh.feature.schedule.data.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class ScheduleDayDto(
    val date : LocalDate,
    val events : List<EventDto>,
)
