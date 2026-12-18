package com.example.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.scoring.Gender
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.ProfileRepository
import com.example.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val profileRepository: ProfileRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun saveInitialProfileAndFinish(
        name: String,
        day: Int,
        month: Int,
        year: Int,
        isLunar: Boolean,
        gender: Gender,
        enableMorningBrief: Boolean,
        enableMung1Ram: Boolean,
        onCompleted: () -> Unit
    ) {
        viewModelScope.launch {
            _errorMessage.value = null
            if (name.isNotBlank() || year in 1920..2026) {
                val res = profileRepository.saveProfile(
                    name = name.ifBlank { "Bản thân" },
                    isLunarInput = isLunar,
                    day = day,
                    month = month,
                    year = year,
                    isLeapMonth = false,
                    birthHourChi = null,
                    gender = gender,
                    setAsDefault = true
                )
                if (res.isFailure) {
                    _errorMessage.value = res.exceptionOrNull()?.message ?: "Ngày sinh không hợp lệ."
                    return@launch
                }
            }
            finishOnboarding(enableMorningBrief, enableMung1Ram, onCompleted)
        }
    }

    fun skipProfileAndFinish(
        enableMorningBrief: Boolean,
        enableMung1Ram: Boolean,
        onCompleted: () -> Unit
    ) {
        viewModelScope.launch {
            finishOnboarding(enableMorningBrief, enableMung1Ram, onCompleted)
        }
    }

    private suspend fun finishOnboarding(
        enableMorningBrief: Boolean,
        enableMung1Ram: Boolean,
        onCompleted: () -> Unit
    ) {
        settingsDataStore.update {
            it.copy(
                morningNotificationEnabled = enableMorningBrief,
                lunarFirstAndFullMoonReminder = enableMung1Ram,
                onboardingCompleted = true
            )
        }
        alarmScheduler.rescheduleAll()
        alarmScheduler.triggerImmediateWidgetUpdate()
        onCompleted()
    }
}
