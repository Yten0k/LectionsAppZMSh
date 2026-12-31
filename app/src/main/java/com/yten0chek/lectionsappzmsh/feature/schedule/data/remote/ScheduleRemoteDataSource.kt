package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote

import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto

interface ScheduleRemoteDataSource {
    suspend fun getSchedule() : List<RemoteScheduleDayDto>
}