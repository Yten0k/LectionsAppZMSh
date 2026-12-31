package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote

import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.parser.ScheduleHtmlParser
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

class ScheduleRemoteDataSourceImpl(
    private val client : HttpClient,
    private val parser: ScheduleHtmlParser
) : ScheduleRemoteDataSource {
    override suspend fun getSchedule(): List<RemoteScheduleDayDto> {
        val response = client.get(SCHEDULE_URL)

        check(response.status.isSuccess()) {
            "Ошибка загрузки расписания: ${response.status}"
        }

        val html = response.bodyAsText()

        return parser.parse(html)
    }

    private companion object {
        const val SCHEDULE_URL = "https://zmsh.space/"
    }
}