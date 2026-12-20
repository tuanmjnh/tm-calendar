package com.example.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.core.calendar.CalendarCache
import com.example.core.scoring.DayScoringEngine
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.QuoteRepository
import com.example.widget.LichVietWidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate

@HiltWorker
class MorningBriefWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val calendarCache: CalendarCache,
    private val scoringEngine: DayScoringEngine,
    private val quoteRepository: QuoteRepository,
    private val settingsDataStore: SettingsDataStore,
    private val alarmScheduler: AlarmScheduler
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settings = settingsDataStore.settingsFlow.first()
        val today = LocalDate.now()
        val dayInfo = calendarCache.getDayInfo(today)

        val shouldShow = settings.morningNotificationEnabled ||
            (settings.lunarFirstAndFullMoonReminder && (dayInfo.isMungMot || dayInfo.isRam))

        if (shouldShow) {
            val score = scoringEngine.scoreDay(dayInfo, settings.scoringWeights)
            val quote = quoteRepository.getQuoteForDateOnce(
                today,
                settings.quoteDisplayMode,
                settings.favoriteQuoteTopics
            )
            NotificationHelper.showMorningBrief(
                context = applicationContext,
                dayInfo = dayInfo,
                scoreResult = score,
                quote = quote,
                remindMung1Ram = settings.lunarFirstAndFullMoonReminder
            )
        }
        LichVietWidgetUpdater.updateIfDateChanged(applicationContext)
        alarmScheduler.scheduleMorningNotification()
        return Result.success()
    }
}
