package com.example.data.repository

import com.example.data.local.db.AgeProfileDao
import com.example.data.local.db.AgeProfileEntity
import com.example.data.local.db.CalendarEventDao
import com.example.data.local.db.CalendarEventEntity
import com.example.data.local.db.QuoteRecordDao
import com.example.data.local.db.QuoteRecordEntity
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class LichVietBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val settings: ThemeAndAppSettings,
    val profiles: List<AgeProfileEntity>,
    val events: List<CalendarEventEntity>,
    val quotes: List<QuoteRecordEntity>
)

@Singleton
class BackupRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val profileDao: AgeProfileDao,
    private val eventDao: CalendarEventDao,
    private val quoteDao: QuoteRecordDao,
    private val json: Json
) {
    suspend fun exportBackupJson(): String {
        val payload = LichVietBackupPayload(
            settings = settingsDataStore.settingsFlow.first(),
            profiles = profileDao.getAllOnce(),
            events = eventDao.getAllOnce(),
            quotes = quoteDao.getAllOnce()
        )
        return json.encodeToString(payload)
    }

    suspend fun importBackupJson(rawJson: String, replaceExisting: Boolean): Result<String> {
        return runCatching {
            val payload = json.decodeFromString<LichVietBackupPayload>(rawJson)
            if (replaceExisting) {
                profileDao.deleteAll()
                eventDao.deleteAll()
                quoteDao.deleteAll()
            }
            payload.profiles.forEach { profileDao.insert(if (replaceExisting) it else it.copy(id = 0L)) }
            payload.events.forEach { eventDao.insert(if (replaceExisting) it else it.copy(id = 0L)) }
            payload.quotes.forEach { quoteDao.upsert(it) }
            settingsDataStore.update { payload.settings }
            "Đã khôi phục ${payload.profiles.size} hồ sơ, ${payload.events.size} sự kiện và cài đặt giao diện."
        }
    }
}
