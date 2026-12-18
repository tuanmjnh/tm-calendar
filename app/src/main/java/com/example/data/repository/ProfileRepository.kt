package com.example.data.repository

import com.example.core.calendar.DiaChi
import com.example.core.calendar.HoNgocDucCalendar
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.Gender
import com.example.data.local.db.AgeProfileDao
import com.example.data.local.db.AgeProfileEntity
import com.example.data.local.prefs.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val dao: AgeProfileDao,
    private val settingsDataStore: SettingsDataStore
) {
    val profilesFlow: Flow<List<AgeProfileDomain>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val activeProfileFlow: Flow<AgeProfileDomain?> = combine(
        profilesFlow,
        settingsDataStore.settingsFlow
    ) { profiles, settings ->
        profiles.firstOrNull { it.id == settings.activeProfileId }
            ?: profiles.firstOrNull { it.isDefault }
            ?: profiles.firstOrNull()
    }

    suspend fun getAllOnce(): List<AgeProfileDomain> =
        dao.getAllOnce().map { it.toDomain() }

    suspend fun getActiveOnce(): AgeProfileDomain? =
        dao.getAllOnce().firstOrNull { it.isDefault }?.toDomain()
            ?: dao.getAllOnce().firstOrNull()?.toDomain()

    suspend fun saveProfile(
        id: Long = 0L,
        name: String,
        isLunarInput: Boolean,
        day: Int,
        month: Int,
        year: Int,
        isLeapMonth: Boolean,
        birthHourChi: DiaChi?,
        gender: Gender,
        setAsDefault: Boolean
    ): Result<Long> {
        val solarDate: LocalDate
        val lunarYear: Int
        val lunarMonth: Int
        val lunarDay: Int

        if (isLunarInput) {
            val converted = HoNgocDucCalendar.convertLunar2Solar(day, month, year, isLeapMonth)
                ?: return Result.failure(IllegalArgumentException("Ngày âm lịch không hợp lệ (hãy kiểm tra ngày 30 hoặc tháng nhuận)."))
            solarDate = converted
            lunarYear = year
            lunarMonth = month
            lunarDay = day
        } else {
            solarDate = runCatching { LocalDate.of(year, month, day) }
                .getOrElse { return Result.failure(IllegalArgumentException("Ngày dương lịch không hợp lệ.")) }
            val converted = HoNgocDucCalendar.convertSolar2Lunar(day, month, year)
            lunarYear = converted.year
            lunarMonth = converted.month
            lunarDay = converted.day
        }

        if (setAsDefault) {
            dao.clearDefaultFlags()
        }

        val entity = AgeProfileEntity(
            id = id,
            name = name.ifBlank { "Hồ sơ ${HoNgocDucCalendar.getYearCanChi(lunarYear).fullVi}" },
            birthSolarEpochDay = solarDate.toEpochDay(),
            birthLunarYear = lunarYear,
            birthLunarMonth = lunarMonth,
            birthLunarDay = lunarDay,
            birthHourChiOrdinal = birthHourChi?.ordinal,
            genderName = gender.name,
            isDefault = setAsDefault || dao.getAllOnce().isEmpty()
        )
        val savedId = dao.insert(entity)
        val finalId = if (id > 0L) id else savedId
        if (entity.isDefault) {
            settingsDataStore.update { it.copy(activeProfileId = finalId) }
        }
        return Result.success(finalId)
    }

    suspend fun selectActiveProfile(id: Long) {
        dao.clearDefaultFlags()
        dao.setDefault(id)
        settingsDataStore.update { it.copy(activeProfileId = id) }
    }

    suspend fun deleteProfile(id: Long) {
        dao.deleteById(id)
    }
}
