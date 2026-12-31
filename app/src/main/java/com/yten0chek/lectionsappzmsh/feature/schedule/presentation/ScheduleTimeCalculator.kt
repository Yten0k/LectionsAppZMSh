package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.Event
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus
import kotlin.collections.asReversed

fun List<ScheduleDay>.getOngoingEventId(
    now: LocalDateTime
): String? {
    for (day in asReversed()) {
        val event = day.events.lastOrNull {
            it.getStartDateTime(day.date) <= now
        } ?: continue

        val endTime = event.endTime ?: return event.id
        val start = event.getStartDateTime(day.date)

        val endDate = if (endTime < event.startTime) {
            start.date.plus(1, DateTimeUnit.DAY)
        } else {
            start.date
        }

        val end = LocalDateTime(endDate, endTime)

        return event.takeIf { now < end }?.id
    }

    return null
}

private fun Event.getStartDateTime(date: LocalDate): LocalDateTime {
    val actualDate = if (isAfterMidnight) {
        date.plus(1, DateTimeUnit.DAY)
    } else {
        date
    }

    return LocalDateTime(actualDate, startTime)
}