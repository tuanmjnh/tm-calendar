package com.example.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.calendar.DayCalendarInfo
import com.example.core.scoring.DayScoreResult
import com.example.data.repository.QuoteItem
import java.time.LocalDate

object NotificationHelper {

    const val CHANNEL_MORNING = "lich_viet_morning"
    const val CHANNEL_EVENTS = "lich_viet_events"
    const val EXTRA_TARGET_EPOCH_DAY = "extra_target_epoch_day"

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val morning = NotificationChannel(
            CHANNEL_MORNING,
            "Điểm tin buổi sáng & Mùng 1 / Rằm",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Tóm tắt ngày âm dương, giờ tốt và trâm ngôn mỗi sáng."
        }
        val events = NotificationChannel(
            CHANNEL_EVENTS,
            "Nhắc sự kiện Âm – Dương",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nhắc nhở ngày giỗ, sinh nhật âm lịch và công việc."
        }
        manager.createNotificationChannel(morning)
        manager.createNotificationChannel(events)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun createOpenDayPendingIntent(context: Context, date: LocalDate, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_EPOCH_DAY, date.toEpochDay())
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showMorningBrief(
        context: Context,
        dayInfo: DayCalendarInfo,
        scoreResult: DayScoreResult,
        quote: QuoteItem,
        remindMung1Ram: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val d = dayInfo.solarDate
        val l = dayInfo.lunarDate
        val goodHours = dayInfo.zodiacHours.filter { it.isHoangDao }.take(3).joinToString(", ") { it.chi.vi }

        val prefix = when {
            remindMung1Ram && dayInfo.isMungMot -> "Mùng 1 Âm lịch · "
            remindMung1Ram && dayInfo.isRam -> "Ngày Rằm Âm lịch · "
            else -> ""
        }

        val title = "${prefix}Hôm nay ${d.dayOfMonth}/${d.monthValue} – ${l.day} tháng ${l.month}${if (l.isLeap) " nhuận" else ""} âm"
        val body = "Điểm ngày ${scoreResult.overallScore} (${scoreResult.grade.labelVi}). Giờ tốt: $goodHours. \"${quote.text}\""

        val notification = NotificationCompat.Builder(context, CHANNEL_MORNING)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(createOpenDayPendingIntent(context, d, 9001))
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(context).notify(9001, notification)
    }

    fun showEventReminder(
        context: Context,
        eventId: Long,
        title: String,
        subtitle: String,
        targetDate: LocalDate
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_EVENTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createOpenDayPendingIntent(context, targetDate, 10_000 + eventId.toInt()))
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(context).notify(10_000 + eventId.toInt(), notification)
    }
}
