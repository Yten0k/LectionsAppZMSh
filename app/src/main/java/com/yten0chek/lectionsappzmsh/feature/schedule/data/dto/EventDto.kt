package com.yten0chek.lectionsappzmsh.feature.schedule.data.dto

import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class EventDto (
    val id : String,
    val title : String,
    val description : String? = null,
    val speaker : SpeakerDto? = null,
    val startTime : LocalTime,
    val endTime : LocalTime? = null,
    val isNotifiable : Boolean,
    val isLocked : Boolean,
    val isAfterMidnight: Boolean,
)
@Serializable
data class SpeakerDto(
    val name : String,
    val credentials : String?
)