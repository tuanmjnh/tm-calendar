package com.example.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.core.calendar.HoNgocDucCalendar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var alarmScheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_MIDNIGHT_REFRESH -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        com.example.widget.LichVietWidgetUpdater.updateAllWidgets(context.applicationContext)
                        alarmScheduler.scheduleMidnightRefresh()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_MORNING_BRIEF -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        com.example.widget.LichVietWidgetUpdater.updateIfDateChanged(context.applicationContext)
                        WorkManager.getInstance(context).enqueue(
                            OneTimeWorkRequestBuilder<MorningBriefWorker>().build()
                        )
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_EVENT_REMINDER -> {
                val eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0L)
                val title = intent.getStringExtra(EXTRA_EVENT_TITLE) ?: "Nhắc lịch TM Lịch Việt"
                val note = intent.getStringExtra(EXTRA_EVENT_NOTE).orEmpty()
                val epochDay = intent.getLongExtra(EXTRA_TARGET_EPOCH_DAY, LocalDate.now().toEpochDay())
                val targetDate = LocalDate.ofEpochDay(epochDay)
                val lunar = HoNgocDucCalendar.convertSolar2Lunar(
                    targetDate.dayOfMonth, targetDate.monthValue, targetDate.year
                )
                val subtitle = buildString {
                    append("${targetDate.dayOfMonth}/${targetDate.monthValue}/${targetDate.year} · Âm ${lunar.day}/${lunar.month}")
                    if (note.isNotBlank()) append(" — $note")
                }
                NotificationHelper.showEventReminder(context, eventId, title, subtitle, targetDate)

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        alarmScheduler.scheduleEventReminders()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_MIDNIGHT_REFRESH = "com.example.lichviet.ACTION_MIDNIGHT_REFRESH"
        const val ACTION_MORNING_BRIEF = "com.example.lichviet.ACTION_MORNING_BRIEF"
        const val ACTION_EVENT_REMINDER = "com.example.lichviet.ACTION_EVENT_REMINDER"
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_EVENT_TITLE = "extra_event_title"
        const val EXTRA_EVENT_NOTE = "extra_event_note"
        const val EXTRA_TARGET_EPOCH_DAY = "extra_target_epoch_day"
    }
}
