package com.example.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.EventRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val eventRepository: EventRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    suspend fun rescheduleAll() {
        scheduleMidnightRefresh()
        scheduleMorningNotification()
        scheduleEventReminders()
    }

    fun scheduleMidnightRefresh() {
        val now = LocalDateTime.now()
        val nextMidnight = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(0, 0, 5))
        val triggerMillis = nextMidnight.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_MIDNIGHT_REFRESH
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_MIDNIGHT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleTrigger(triggerMillis, pi)

        // WorkManager dự phòng kiểm tra mỗi giờ để bảo đảm widget luôn cập nhật khi qua ngày mới
        // kể cả khi hệ thống hoãn alarm chính do chế độ tiết kiệm pin
        val initialDelay = Duration.between(now, nextMidnight).toMinutes().coerceIn(1, 60)
        val periodic = PeriodicWorkRequestBuilder<MidnightRefreshWorker>(1, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "lich_viet_midnight_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            periodic
        )
    }

    suspend fun scheduleMorningNotification() {
        val settings = settingsDataStore.settingsFlow.first()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_MORNING_BRIEF
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_MORNING,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)

        if (!settings.morningNotificationEnabled && !settings.lunarFirstAndFullMoonReminder) {
            WorkManager.getInstance(context).cancelUniqueWork("lich_viet_morning_brief")
            return
        }

        val now = LocalDateTime.now()
        var target = LocalDateTime.of(
            LocalDate.now(),
            LocalTime.of(settings.morningNotificationHour.coerceIn(0, 23), settings.morningNotificationMinute.coerceIn(0, 59))
        )
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val triggerMillis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        scheduleTrigger(triggerMillis, pi)
    }

    suspend fun scheduleEventReminders() {
        val events = eventRepository.getAllOnce()
        val now = LocalDateTime.now()
        events.forEach { event ->
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderReceiver.ACTION_EVENT_REMINDER
                putExtra(ReminderReceiver.EXTRA_EVENT_ID, event.id)
                putExtra(ReminderReceiver.EXTRA_EVENT_TITLE, event.title)
                putExtra(ReminderReceiver.EXTRA_EVENT_NOTE, event.note)
            }
            val requestCode = REQ_EVENT_BASE + (event.id.toInt() and 0x7FFF)
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)

            val triggerDateTime = eventRepository.nextReminderDateTime(event, now)
            if (triggerDateTime != null) {
                val occ = eventRepository.resolveNextOccurrence(event, triggerDateTime.toLocalDate())
                val updatedIntent = Intent(intent).apply {
                    putExtra(
                        ReminderReceiver.EXTRA_TARGET_EPOCH_DAY,
                        (occ?.nextSolarDate ?: triggerDateTime.toLocalDate()).toEpochDay()
                    )
                }
                val updatedPi = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    updatedIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val triggerMillis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                scheduleTrigger(triggerMillis, updatedPi)
            }
        }
    }

    fun triggerImmediateWidgetUpdate() {
        val req = OneTimeWorkRequestBuilder<MidnightRefreshWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "lich_viet_instant_widget_refresh",
            ExistingWorkPolicy.REPLACE,
            req
        )
    }

    private fun scheduleTrigger(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    companion object {
        private const val REQ_MIDNIGHT = 1001
        private const val REQ_MORNING = 1002
        private const val REQ_EVENT_BASE = 20_000
    }
}
