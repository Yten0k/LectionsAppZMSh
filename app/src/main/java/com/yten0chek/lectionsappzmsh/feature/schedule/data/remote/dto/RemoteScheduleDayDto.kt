package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RemoteScheduleDayDto(
    val id : Long,
    val documentId : String,
    val date : String,
    val events : List<RemoteEventDto>,
)
