package com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.parser

import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.dto.RemoteScheduleDayDto
import kotlinx.serialization.json.*

class ScheduleHtmlParser {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val scriptRegex = Regex(
        """self\.__next_f\.push\((.*?)\)\s*;?\s*</script>""",
        RegexOption.DOT_MATCHES_ALL
    )

    fun parse(html: String): List<RemoteScheduleDayDto> {
        val payload = scriptRegex.findAll(html)
            .mapNotNull { match ->
                val array = json.parseToJsonElement(
                    match.groupValues[1]
                ) as? JsonArray ?: return@mapNotNull null

                if (array.firstOrNull()?.jsonPrimitive?.intOrNull != 1)
                    return@mapNotNull null

                array.getOrNull(1)?.jsonPrimitive?.contentOrNull
            }
            .joinToString("")

        val scheduleLine = payload.lineSequence()
            .firstOrNull { it.contains("\"scheduleDays\":") }
            ?: error("Расписание не найдено")

        val root = json.parseToJsonElement(
            scheduleLine.substringAfter(':')
        ).jsonArray

        val scheduleDays = root
            .filterIsInstance<JsonObject>()
            .firstNotNullOfOrNull { it["scheduleDays"] }
            ?: error("Поле scheduleDays отсутствует")

        val result = json.decodeFromJsonElement<
                List<RemoteScheduleDayDto>
                >(scheduleDays)

        require(result.isNotEmpty()) {
            "Получено пустое расписание"
        }

        return result
    }
}