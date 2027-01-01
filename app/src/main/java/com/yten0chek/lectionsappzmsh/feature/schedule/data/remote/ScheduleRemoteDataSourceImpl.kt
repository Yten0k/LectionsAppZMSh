package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote

import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.parser.ScheduleHtmlParser
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray


private const val MAX_RESPONSE_SIZE = 700 * 1024
class ScheduleRemoteDataSourceImpl(
    private val client : HttpClient,
    private val parser: ScheduleHtmlParser
) : ScheduleRemoteDataSource {
    override suspend fun getSchedule(): List<RemoteScheduleDayDto> {
        return client.prepareGet(SCHEDULE_URL).execute { response ->
            check(response.status.isSuccess()) {
                "Ошибка загрузки расписания: ${response.status}"
            }

            val bytes = response.bodyAsChannel()
                .readRemaining(MAX_RESPONSE_SIZE + 1L)
                .readByteArray()

            check(bytes.size <= MAX_RESPONSE_SIZE) {
                "Превышен допустимый размер расписания"
            }

            parser.parse(bytes.decodeToString())
        }
    }

    private companion object {
        const val SCHEDULE_URL = "https://zmsh.space/"
    }
}