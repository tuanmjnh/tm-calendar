package com.example.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.widget.LichVietWidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class MidnightRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val alarmScheduler: AlarmScheduler
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        LichVietWidgetUpdater.updateAllWidgets(applicationContext)
        alarmScheduler.scheduleMidnightRefresh()
        return Result.success()
    }
}
