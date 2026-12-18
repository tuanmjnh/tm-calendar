package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.calendar.DiaChi
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.Gender
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
@Entity(tableName = "age_profiles")
data class AgeProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val birthSolarEpochDay: Long,
    val birthLunarYear: Int,
    val birthLunarMonth: Int,
    val birthLunarDay: Int,
    val birthHourChiOrdinal: Int? = null,
    val genderName: String = Gender.NAM.name,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): AgeProfileDomain = AgeProfileDomain(
        id = id,
        name = name,
        birthDateSolar = LocalDate.ofEpochDay(birthSolarEpochDay),
        birthLunarYear = birthLunarYear,
        birthLunarMonth = birthLunarMonth,
        birthLunarDay = birthLunarDay,
        birthHourChi = birthHourChiOrdinal?.let { DiaChi.entries.getOrNull(it) },
        gender = runCatching { Gender.valueOf(genderName) }.getOrDefault(Gender.NAM),
        isDefault = isDefault
    )
}
