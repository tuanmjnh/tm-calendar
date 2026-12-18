package com.example.feature.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.DiaChi
import com.example.core.calendar.HoNgocDucCalendar
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.CompatibilityEngine
import com.example.core.scoring.Gender
import com.example.core.scoring.YearOverviewResult
import com.example.data.repository.ProfileRepository
import com.example.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ProfilesUiState(
    val profiles: List<AgeProfileDomain> = emptyList(),
    val activeProfile: AgeProfileDomain? = null,
    val yearOverview: YearOverviewResult? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ProfilesViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val compatibilityEngine: CompatibilityEngine,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfilesUiState> = combine(
        profileRepository.profilesFlow,
        profileRepository.activeProfileFlow,
        errorFlow
    ) { profiles, active, err ->
        val today = LocalDate.now()
        val currentLunarYear = HoNgocDucCalendar.convertSolar2Lunar(
            today.dayOfMonth, today.monthValue, today.year
        ).year
        val overview = active?.let {
            compatibilityEngine.evaluateYearOverview(it, currentLunarYear)
        }
        ProfilesUiState(
            profiles = profiles,
            activeProfile = active,
            yearOverview = overview,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfilesUiState()
    )

    fun saveProfile(
        id: Long = 0L,
        name: String,
        isLunar: Boolean,
        day: Int,
        month: Int,
        year: Int,
        isLeapMonth: Boolean,
        hourChi: DiaChi?,
        gender: Gender,
        setAsDefault: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val res = profileRepository.saveProfile(
                id = id,
                name = name,
                isLunarInput = isLunar,
                day = day,
                month = month,
                year = year,
                isLeapMonth = isLeapMonth,
                birthHourChi = hourChi,
                gender = gender,
                setAsDefault = setAsDefault
            )
            res.onSuccess {
                errorFlow.value = null
                alarmScheduler.triggerImmediateWidgetUpdate()
                onSuccess()
            }.onFailure {
                errorFlow.value = it.message ?: "Không thể lưu hồ sơ."
            }
        }
    }

    fun selectActive(id: Long) {
        viewModelScope.launch {
            profileRepository.selectActiveProfile(id)
            alarmScheduler.triggerImmediateWidgetUpdate()
        }
    }

    fun deleteProfile(id: Long) {
        viewModelScope.launch {
            profileRepository.deleteProfile(id)
            alarmScheduler.triggerImmediateWidgetUpdate()
        }
    }

    fun clearError() {
        errorFlow.value = null
    }
}
