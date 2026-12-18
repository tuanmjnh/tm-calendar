package com.example.feature.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.db.CalendarEventEntity
import com.example.data.local.db.EventCategory
import com.example.data.local.db.EventRepeatType
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.EventRepository
import com.example.data.repository.ResolvedEventOccurrence
import com.example.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class EventsUiState(
    val upcomingEvents: List<ResolvedEventOccurrence> = emptyList(),
    val allEvents: List<CalendarEventEntity> = emptyList(),
    val morningNotificationEnabled: Boolean = true,
    val lunarReminderEnabled: Boolean = true,
    val canExactAlarm: Boolean = true
)

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val settingsDataStore: SettingsDataStore,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    val uiState: StateFlow<EventsUiState> = combine(
        eventRepository.eventsFlow,
        settingsDataStore.settingsFlow
    ) { events, settings ->
        val today = LocalDate.now()
        val upcoming = events.mapNotNull { eventRepository.resolveNextOccurrence(it, today) }
            .sortedBy { it.daysRemaining }
        EventsUiState(
            upcomingEvents = upcoming,
            allEvents = events,
            morningNotificationEnabled = settings.morningNotificationEnabled,
            lunarReminderEnabled = settings.lunarFirstAndFullMoonReminder,
            canExactAlarm = alarmScheduler.canScheduleExactAlarms()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EventsUiState()
    )

    fun saveEvent(
        title: String,
        note: String,
        category: EventCategory,
        isLunar: Boolean,
        day: Int,
        month: Int,
        year: Int,
        isLeap: Boolean,
        hour: Int,
        minute: Int,
        repeatType: EventRepeatType,
        remindMinutesBefore: Int
    ) {
        viewModelScope.launch {
            eventRepository.saveEvent(
                CalendarEventEntity(
                    title = title.ifBlank { "Sự kiện TM Lịch Việt" },
                    note = note,
                    categoryName = category.name,
                    isLunar = isLunar,
                    day = day,
                    month = month,
                    year = year,
                    isLeapMonth = isLeap,
                    hour = hour.coerceIn(0, 23),
                    minute = minute.coerceIn(0, 59),
                    repeatTypeName = repeatType.name,
                    remindMinutesBefore = remindMinutesBefore
                )
            )
            alarmScheduler.scheduleEventReminders()
            alarmScheduler.triggerImmediateWidgetUpdate()
        }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch {
            eventRepository.deleteEvent(id)
            alarmScheduler.scheduleEventReminders()
            alarmScheduler.triggerImmediateWidgetUpdate()
        }
    }

    fun toggleMorningNotification(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.update { it.copy(morningNotificationEnabled = enabled) }
            alarmScheduler.scheduleMorningNotification()
        }
    }

    fun toggleLunarReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.update { it.copy(lunarFirstAndFullMoonReminder = enabled) }
            alarmScheduler.scheduleMorningNotification()
        }
    }
}
