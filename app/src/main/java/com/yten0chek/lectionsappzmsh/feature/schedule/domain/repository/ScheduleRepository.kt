package com.yten0chek.lectionsappzmsh.feature.schedule.domain.repository

import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    suspend fun getSchedule() : Flow<List<ScheduleDay>>

    suspend fun updateSchedule()
}