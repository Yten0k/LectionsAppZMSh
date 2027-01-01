package com.yten0chek.lectionsappzmsh.feature.schedule.data.local

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yten0chek.lectionsappzmsh.feature.schedule.data.dto.ScheduleDayDto
import com.yten0chek.lectionsappzmsh.feature.schedule.data.mapper.validateSchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ScheduleLocalDataSourceImpl(
    private val context: Context
) : ScheduleLocalDataSource {
    override suspend fun getSchedule(): Flow<List<ScheduleDayDto>> =
        context.dataStore.data.map{ preferences ->
            val json = preferences[scheduleKey] ?: return@map emptyList()
            try {
                Json.decodeFromString<List<ScheduleDayDto>>(json)
            } catch (e: IllegalArgumentException) {
                emptyList()
            }
        }

    override suspend fun putSchedule(newSchedule: List<ScheduleDayDto>) {
        context.dataStore.edit { preferences ->
            preferences[scheduleKey] = Json.encodeToString(newSchedule)
        }
    }

    companion object {
        private val Context.dataStore by preferencesDataStore(
            name = "schedule",
            corruptionHandler = ReplaceFileCorruptionHandler {
                emptyPreferences()
            }
        )
        private val scheduleKey = stringPreferencesKey("schedule")
    }
}