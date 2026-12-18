package com.example.feature.finder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.CalendarCache
import com.example.core.calendar.DayCalendarInfo
import com.example.core.scoring.AgeProfileDomain
import com.example.core.scoring.CompatibilityEngine
import com.example.core.scoring.DayPurpose
import com.example.core.scoring.DayScoringEngine
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

enum class SearchRangeMonths(val months: Long, val labelVi: String) {
    ONE(1, "1 tháng tới"),
    THREE(3, "3 tháng tới"),
    SIX(6, "6 tháng tới"),
    TWELVE(12, "1 năm tới")
}

data class GoodDayCandidate(
    val dayInfo: DayCalendarInfo,
    val combinedScore: Int,
    val purposeScore: Int,
    val bestHours: List<String>,
    val note: String
)

data class GoodDayFinderUiState(
    val selectedPurpose: DayPurpose = DayPurpose.KHAI_TRUONG,
    val selectedRange: SearchRangeMonths = SearchRangeMonths.THREE,
    val profiles: List<AgeProfileDomain> = emptyList(),
    val primaryProfileId: Long? = null,
    val partnerProfileId: Long? = null,
    val isSearching: Boolean = false,
    val results: List<GoodDayCandidate> = emptyList()
)

@HiltViewModel
class GoodDayFinderViewModel @Inject constructor(
    private val calendarCache: CalendarCache,
    private val scoringEngine: DayScoringEngine,
    private val compatibilityEngine: CompatibilityEngine,
    private val profileRepository: ProfileRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val purposeFlow = MutableStateFlow(DayPurpose.KHAI_TRUONG)
    private val rangeFlow = MutableStateFlow(SearchRangeMonths.THREE)
    private val primaryProfileIdFlow = MutableStateFlow<Long?>(null)
    private val partnerProfileIdFlow = MutableStateFlow<Long?>(null)
    private val isSearchingFlow = MutableStateFlow(false)
    private val resultsFlow = MutableStateFlow<List<GoodDayCandidate>>(emptyList())

    val uiState: StateFlow<GoodDayFinderUiState> = combine(
        purposeFlow,
        rangeFlow,
        profileRepository.profilesFlow,
        primaryProfileIdFlow,
        partnerProfileIdFlow,
        isSearchingFlow,
        resultsFlow
    ) { values ->
        val purpose = values[0] as DayPurpose
        val range = values[1] as SearchRangeMonths
        @Suppress("UNCHECKED_CAST")
        val profiles = values[2] as List<AgeProfileDomain>
        val p1 = (values[3] as Long?) ?: profiles.firstOrNull { it.isDefault }?.id ?: profiles.firstOrNull()?.id
        val p2 = values[4] as Long?
        val searching = values[5] as Boolean
        @Suppress("UNCHECKED_CAST")
        val results = values[6] as List<GoodDayCandidate>
        GoodDayFinderUiState(purpose, range, profiles, p1, p2, searching, results)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GoodDayFinderUiState()
    )

    init {
        searchTopDays()
    }

    fun selectPurpose(purpose: DayPurpose) {
        purposeFlow.value = purpose
        searchTopDays()
    }

    fun selectRange(range: SearchRangeMonths) {
        rangeFlow.value = range
        searchTopDays()
    }

    fun selectPrimaryProfile(id: Long?) {
        primaryProfileIdFlow.value = id
        searchTopDays()
    }

    fun selectPartnerProfile(id: Long?) {
        partnerProfileIdFlow.value = id
        searchTopDays()
    }

    fun searchTopDays() {
        viewModelScope.launch {
            isSearchingFlow.value = true
            val settings = settingsDataStore.settingsFlow.first()
            val profiles = profileRepository.getAllOnce()
            val primary = profiles.firstOrNull { it.id == (primaryProfileIdFlow.value ?: settings.activeProfileId) }
                ?: profiles.firstOrNull()
            val partner = if (purposeFlow.value == DayPurpose.CUOI_HOI) {
                profiles.firstOrNull { it.id == partnerProfileIdFlow.value }
            } else null

            val purpose = purposeFlow.value
            val end = LocalDate.now().plusMonths(rangeFlow.value.months)

            val ranked = withContext(Dispatchers.Default) {
                val list = mutableListOf<GoodDayCandidate>()
                var cursor = LocalDate.now()
                while (!cursor.isAfter(end)) {
                    val info = calendarCache.getDayInfoSync(cursor)
                    val score = scoringEngine.scoreDay(info, settings.scoringWeights)
                    val pScore = score.purposeScores.first { it.purpose == purpose }.score

                    val combined: Int
                    val hours: List<String>
                    val note: String

                    if (primary != null && partner != null && primary.id != partner.id) {
                        val r1 = compatibilityEngine.evaluateDayForProfile(info, score, primary)
                        val r2 = compatibilityEngine.evaluateDayForProfile(info, score, partner)
                        combined = (pScore * 0.4f + r1.personalScore * 0.3f + r2.personalScore * 0.3f).roundToInt()
                        hours = r1.bestHoursForAge.intersect(r2.bestHoursForAge.toSet()).toList()
                            .ifEmpty { r1.bestHoursForAge }
                        note = "Hợp cả ${primary.name} (${r1.personalScore}đ) & ${partner.name} (${r2.personalScore}đ)"
                    } else if (primary != null) {
                        val r1 = compatibilityEngine.evaluateDayForProfile(info, score, primary)
                        combined = (pScore * 0.55f + r1.personalScore * 0.45f).roundToInt()
                        hours = r1.bestHoursForAge
                        note = r1.compatibilityFactors.firstOrNull()?.title ?: "Hợp tuổi ${primary.name}"
                    } else {
                        combined = pScore
                        hours = info.zodiacHours.filter { it.isHoangDao }.map { "${it.chi.vi} (${it.chi.timeRange})" }
                        note = "Trực ${score.truc.name} · Sao ${score.tu.name}"
                    }

                    list.add(GoodDayCandidate(info, combined, pScore, hours.take(3), note))
                    cursor = cursor.plusDays(1)
                }
                list.sortedByDescending { it.combinedScore }.take(15)
            }

            resultsFlow.value = ranked
            isSearchingFlow.value = false
        }
    }
}
