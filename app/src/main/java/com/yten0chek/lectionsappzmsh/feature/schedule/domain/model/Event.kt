package com.yten0chek.lectionsappzmsh.feature.schedule.domain.model

import kotlinx.datetime.LocalTime

data class Event(
    val id : String,
    val title : String,
    val speaker : Speaker?,
    val description : String?,
    val startTime : LocalTime,
    val endTime : LocalTime?,
    val isNotifiable : Boolean,
    val isLocked : Boolean,
    val isAfterMidnight: Boolean,
)

data class Speaker(
    val name : String,
    val credentials : String?
)
