package com.example.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calendar.CalendarCache
import com.example.core.calendar.DayCalendarInfo
import com.example.core.scoring.DayScoreResult
import com.example.core.scoring.DayScoringEngine
import com.example.data.local.db.CalendarEventEntity
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.data.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

enum class CalendarViewMode(val labelVi: String) {
    MONTH("Tháng"),
    WEEK("Tuần"),
    DAY("Ngày"),
    YEAR("Năm")
}

data class CalendarDayCell(
    val info: DayCalendarInfo,
    val score: DayScoreResult,
    val events: List<CalendarEventEntity>
)

data class CalendarUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.now(),
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val monthCells: List<CalendarDayCell> = emptyList(),
    val yearSummaryMonths: List<Pair<YearMonth, DayCalendarInfo>> = emptyList(),
    val selectedCell: CalendarDayCell? = null,
    val settings: ThemeAndAppSettings = ThemeAndAppSettings()
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val calendarCache: CalendarCache,
    private val scoringEngine: DayScoringEngine,
    private val eventRepository: EventRepository,
    settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val currentMonthFlow = MutableStateFlow(YearMonth.now())
    private val viewModeFlow = MutableStateFlow(CalendarViewMode.MONTH)

    val uiState: StateFlow<CalendarUiState> = combine(
        selectedDateFlow,
        currentMonthFlow,
        viewModeFlow,
        eventRepository.eventsFlow,
        settingsDataStore.settingsFlow
    ) { selectedDate, month, mode, events, settings ->
        val days = calendarCache.getMonthDays(month)
        val cells = days.map { info ->
            val score = scoringEngine.scoreDay(info, settings.scoringWeights)
            val dayEvents = events.filter { eventRepository.occursOnDate(it, info.solarDate) }
            CalendarDayCell(info, score, dayEvents)
        }
        val selectedInfo = calendarCache.getDayInfo(selectedDate)
        val selectedCell = CalendarDayCell(
            info = selectedInfo,
            score = scoringEngine.scoreDay(selectedInfo, settings.scoringWeights),
            events = events.filter { eventRepository.occursOnDate(it, selectedDate) }
        )
        val yearOverview = if (mode == CalendarViewMode.YEAR) {
            (1..12).map { m ->
                val ym = YearMonth.of(month.year, m)
                ym to calendarCache.getDayInfo(ym.atDay(1))
            }
        } else emptyList()

        CalendarUiState(
            selectedDate = selectedDate,
            currentMonth = month,
            viewMode = mode,
            monthCells = cells,
            yearSummaryMonths = yearOverview,
            selectedCell = selectedCell,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
        currentMonthFlow.value = YearMonth.from(date)
    }

    fun setMonth(yearMonth: YearMonth) {
        currentMonthFlow.value = yearMonth
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        selectedDateFlow.value = today
        currentMonthFlow.value = YearMonth.from(today)
    }

    fun setViewMode(mode: CalendarViewMode) {
        viewModeFlow.value = mode
    }
}
