package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RemoteEventDto(
    val id : Long,
    val documentId : String,
    val title : String,
    val start : String,
    val end : String?,
    val isAfterMidnight : Boolean,
    val description : String?,
    val speaker : RemoteSpeakerDto?,
)

@Serializable
data class RemoteSpeakerDto(
    val id : Long,
    val documentId : String,
    val name : String,
    val credentials : String?,
)
