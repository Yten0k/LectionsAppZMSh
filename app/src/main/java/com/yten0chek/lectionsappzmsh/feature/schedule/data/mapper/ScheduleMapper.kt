package com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper

import android.util.Log.i
import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.EventDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.ScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.SpeakerDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteEventDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteSpeakerDto
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.Event
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.Speaker
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toLocalTime
import java.util.Locale.getDefault
import kotlin.Boolean

fun Event.toDto(): EventDto = EventDto(
    id = id,
    title = title,
    description = description,
    speaker = speaker?.toDto(),
    startTime = startTime,
    endTime = endTime,
    isNotifiable = isNotifiable,
    isLocked = isLocked,
    isAfterMidnight = isAfterMidnight,
)

fun Speaker.toDto() = SpeakerDto(name = name, credentials = credentials)

fun EventDto.toDomain() = Event(
    id = id,
    title = title,
    description = description,
    speaker = speaker?.toDomain(),
    startTime = startTime,
    endTime = endTime,
    isNotifiable = isNotifiable,
    isLocked = isLocked,
    isAfterMidnight = isAfterMidnight,
)

fun SpeakerDto.toDomain() = Speaker(name = name, credentials = credentials)

fun ScheduleDay.toDto() = ScheduleDayDto(
    date = date,
    events = events.map { event -> event.toDto() }
)

fun ScheduleDayDto.toDomain() = ScheduleDay(
    date = date,
    events = events.map { event -> event.toDomain() }
)

fun RemoteSpeakerDto.toDto() = SpeakerDto(name = name, credentials = credentials)

fun RemoteEventDto.toDto(date: String) = EventDto(
    id = "${date}_$documentId",
    title = title,
    description = description,
    speaker = speaker?.toDto(),
    startTime = LocalTime.parse(start),
    endTime = end?.let { LocalTime.parse(it) },
    isNotifiable = isDefault(title, id, speaker != null, false),
    isLocked = isDefault(title, id, speaker != null, true),
    isAfterMidnight = isAfterMidnight
)

fun RemoteScheduleDayDto.toDto() = ScheduleDayDto(
    date = LocalDate.parse(date),
    events = events.map { event -> event.toDto(date) }
)

fun List<ScheduleDayDto>.mergeWithOldSchedule(
    oldSchedule: List<ScheduleDayDto>
): List<ScheduleDayDto> {

    val oldEvents = oldSchedule
        .flatMap { it.events }
        .associateBy { it.id }

    return map { day ->
        day.copy(
            events = day.events.map { event ->
                val oldEvent = oldEvents[event.id]

                if (oldEvent != null && !event.isLocked) {
                    event.copy(isNotifiable = oldEvent.isNotifiable)
                } else {
                    event
                }
            }
        )
    }
}

fun isDefault(name: String, id: Long, haveSpeaker: Boolean, isNotifiable: Boolean): Boolean =
    when {
        haveSpeaker -> true
        name.lowercase().contains("отбой") || id == 70L -> true
        !isNotifiable -> false
        name.lowercase().contains("завтрак") || id == 66L -> true
        name.lowercase().contains("обед") || id == 67L -> true
        name.lowercase().contains("ужин") || id == 68L -> true

        else -> false
    }

fun List<ScheduleDayDto>.validateSchedule() {
    val dates = mutableSetOf<LocalDate>()
    val eventIds = mutableSetOf<String>()

    for (day in this) {
        require(dates.add(day.date)) {
            "Повторяющаяся дата: ${day.date}"
        }

        for (event in day.events) {
            require(eventIds.add(event.id)) {
                "Повторяющийся ID мероприятия: ${event.id}"
            }
        }
    }
}