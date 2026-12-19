package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dagger.hilt.android.EntryPointAccessors
import java.time.LocalDate

class UpcomingEventsWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val today = LocalDate.now()
        val eventRepo = entryPoint.eventRepository()
        val upcoming = eventRepo.getAllOnce()
            .mapNotNull { eventRepo.resolveNextOccurrence(it, today) }
            .sortedBy { it.daysRemaining }
            .take(3)
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            val accent = Color(config.accentHex)
            val mainText = widgetTextColor(config, isSysDark)
            val subText = widgetSubTextColor(config, isSysDark)

            GlanceGlassFrame(config = config, isSystemDark = isSysDark, onClick = openDateAction(context, today)) {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Text(
                        text = "SỰ KIỆN SẮP TỚI",
                        style = TextStyle(color = ColorProvider(accent), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    if (upcoming.isEmpty()) {
                        Text(
                            text = "Chưa có sự kiện nào. Chạm để thêm ngày giỗ hoặc lịch nhắc âm dương.",
                            style = TextStyle(color = ColorProvider(subText), fontSize = 12.sp)
                        )
                    } else {
                        val rowBg = widgetCellFillColor(config, isSysDark)
                        upcoming.forEach { item ->
                            val remainLabel = if (item.daysRemaining == 0L) "Hôm nay" else "Còn ${item.daysRemaining} ngày"
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .background(ColorProvider(rowBg))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.Vertical.CenterVertically
                            ) {
                                Text(
                                    text = "• ${item.event.title}",
                                    style = TextStyle(color = ColorProvider(mainText), fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                    modifier = GlanceModifier.defaultWeight(),
                                    maxLines = 1
                                )
                                Text(
                                    text = remainLabel,
                                    style = TextStyle(color = ColorProvider(accent), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(modifier = GlanceModifier.height(3.dp))
                        }
                    }
                }
            }
        }
    }
}

class UpcomingEventsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = UpcomingEventsWidget()
}
