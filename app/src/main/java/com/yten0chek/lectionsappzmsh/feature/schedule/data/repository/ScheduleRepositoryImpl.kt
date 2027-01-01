package com.yten0chek.lectionsappzmsh.feature.schedule.data.repository

import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.ScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.local.ScheduleLocalDataSource
import com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper.mergeWithOldSchedule
import com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper.toDomain
import com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper.toDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper.validateSchedule
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.ScheduleRemoteDataSource
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import okhttp3.Response

class ScheduleRepositoryImpl(
    private val remote: ScheduleRemoteDataSource,
    private val local: ScheduleLocalDataSource,
) : ScheduleRepository {

    override suspend fun getSchedule(): Flow<List<ScheduleDay>> {
        return local.getSchedule().map { days ->
            days.map { day -> day.toDomain() }
        }
    }

    override suspend fun updateSchedule() {
        val newSchedule = remote.getSchedule().map { it.toDto() }
        newSchedule.validateSchedule()
        val oldSchedule = local.getSchedule().first()

        local.putSchedule(
            newSchedule.mergeWithOldSchedule(oldSchedule)
        )
    }
}