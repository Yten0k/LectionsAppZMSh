package com.yten0chek.lectionsappzmsh.feature.schedule.data.local

import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.ScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.coroutines.flow.Flow

interface ScheduleLocalDataSource {
    suspend fun getSchedule() : Flow<List<ScheduleDayDto>>

    suspend fun putSchedule(newSchedule : List<ScheduleDayDto>)
}