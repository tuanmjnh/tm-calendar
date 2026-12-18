package com.example.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.CalendarCache
import com.example.core.calendar.CountdownItem
import com.example.core.calendar.DayCalendarInfo
import com.example.core.calendar.VietnameseHolidays
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.CompatibilityEngine
import com.example.core.scoring.DayScoreResult
import com.example.core.scoring.DayScoringEngine
import com.example.core.scoring.PersonalizedDayResult
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.data.repository.ProfileRepository
import com.example.data.repository.QuoteItem
import com.example.data.repository.QuoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TodayUiState(
    val isLoading: Boolean = true,
    val dayInfo: DayCalendarInfo? = null,
    val dayScore: DayScoreResult? = null,
    val profiles: List<AgeProfileDomain> = emptyList(),
    val activeProfile: AgeProfileDomain? = null,
    val personalResult: PersonalizedDayResult? = null,
    val countdowns: List<CountdownItem> = emptyList(),
    val todayQuote: QuoteItem? = null,
    val settings: ThemeAndAppSettings = ThemeAndAppSettings()
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val calendarCache: CalendarCache,
    private val scoringEngine: DayScoringEngine,
    private val compatibilityEngine: CompatibilityEngine,
    private val vietnameseHolidays: VietnameseHolidays,
    private val profileRepository: ProfileRepository,
    private val quoteRepository: QuoteRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val quoteRefreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<TodayUiState> = combine(
        settingsDataStore.settingsFlow,
        profileRepository.profilesFlow,
        profileRepository.activeProfileFlow,
        quoteRepository.allQuotesFlow,
        quoteRefreshTrigger
    ) { settings, profiles, activeProfile, allQuotes, trigger ->
        val today = LocalDate.now()
        val dayInfo = calendarCache.getDayInfo(today)
        val dayScore = scoringEngine.scoreDay(dayInfo, settings.scoringWeights)
        val personal = activeProfile?.let {
            compatibilityEngine.evaluateDayForProfile(dayInfo, dayScore, it)
        }
        val countdowns = vietnameseHolidays.getUpcomingCountdowns(today).take(4)

        val pool = if (settings.favoriteQuoteTopics.isEmpty()) allQuotes
        else allQuotes.filter { it.topic in settings.favoriteQuoteTopics }.ifEmpty { allQuotes }

        val quote = if (pool.isEmpty()) null else {
            val idx = if (trigger > 0) {
                kotlin.math.abs((today.toEpochDay().toInt() + trigger * 13) % pool.size)
            } else {
                kotlin.math.abs((today.toEpochDay().toInt() * 31 + today.year * 7) % pool.size)
            }
            pool[idx]
        }

        TodayUiState(
            isLoading = false,
            dayInfo = dayInfo,
            dayScore = dayScore,
            profiles = profiles,
            activeProfile = activeProfile,
            personalResult = personal,
            countdowns = countdowns,
            todayQuote = quote,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState()
    )

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            profileRepository.selectActiveProfile(profileId)
        }
    }

    fun nextQuote() {
        quoteRefreshTrigger.value += 1
    }

    fun toggleQuoteFavorite(quote: QuoteItem) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(quote)
        }
    }
}
