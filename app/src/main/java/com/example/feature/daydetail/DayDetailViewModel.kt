package com.example.feature.daydetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.CalendarCache
import com.example.core.calendar.DayCalendarInfo
import com.example.core.scoring.CompatibilityEngine
import com.example.core.scoring.DayScoreResult
import com.example.core.scoring.DayScoringEngine
import com.example.core.scoring.PersonalizedDayResult
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class DayDetailUiState(
    val isLoading: Boolean = true,
    val dayInfo: DayCalendarInfo? = null,
    val dayScore: DayScoreResult? = null,
    val personalResult: PersonalizedDayResult? = null,
    val showHanNom: Boolean = true
)

@HiltViewModel
class DayDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val calendarCache: CalendarCache,
    private val scoringEngine: DayScoringEngine,
    private val compatibilityEngine: CompatibilityEngine,
    profileRepository: ProfileRepository,
    settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val epochDay: Long = savedStateHandle.get<Long>("epochDay") ?: LocalDate.now().toEpochDay()
    private val targetDate: LocalDate = LocalDate.ofEpochDay(epochDay)

    val uiState: StateFlow<DayDetailUiState> = combine(
        settingsDataStore.settingsFlow,
        profileRepository.activeProfileFlow
    ) { settings, activeProfile ->
        val info = calendarCache.getDayInfo(targetDate)
        val score = scoringEngine.scoreDay(info, settings.scoringWeights)
        val personal = activeProfile?.let {
            compatibilityEngine.evaluateDayForProfile(info, score, it)
        }
        DayDetailUiState(
            isLoading = false,
            dayInfo = info,
            dayScore = score,
            personalResult = personal,
            showHanNom = settings.showHanNom
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DayDetailUiState()
    )
}
