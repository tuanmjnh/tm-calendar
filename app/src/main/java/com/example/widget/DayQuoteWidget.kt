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
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DayQuoteWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val settings = entryPoint.settingsDataStore().settingsFlow.first()
        val today = LocalDate.now()
        val dayInfo = entryPoint.calendarCache().getDayInfo(today)
        val topics = if (config.quoteTopic.isNotBlank()) setOf(config.quoteTopic) else settings.favoriteQuoteTopics
        val quote = entryPoint.quoteRepository().getQuoteForDateOnce(today, settings.quoteDisplayMode, topics)
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            val accent = Color(config.accentHex)
            val mainText = widgetTextColor(config, isSysDark)
            val subText = widgetSubTextColor(config, isSysDark)
            val scale = config.fontScale.coerceIn(0.85f, 1.3f)

            GlanceGlassFrame(config = config, isSystemDark = isSysDark, onClick = openDateAction(context, today)) {
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Column(
                        modifier = GlanceModifier.background(ColorProvider(accent)).padding(10.dp),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        Text(
                            text = today.dayOfMonth.toString(),
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = (28 * scale).sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Th.${today.monthValue}",
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = (11 * scale).sp)
                        )
                        Text(
                            text = "Âm ${dayInfo.lunarDate.day}/${dayInfo.lunarDate.month}",
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = (11 * scale).sp, fontWeight = FontWeight.Medium)
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "“${quote.text}”",
                            style = TextStyle(color = ColorProvider(mainText), fontSize = (13 * scale).sp, fontWeight = FontWeight.Medium),
                            maxLines = 3
                        )
                        Text(
                            text = "— ${quote.author}",
                            style = TextStyle(color = ColorProvider(subText), fontSize = (11 * scale).sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

class DayQuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DayQuoteWidget()
}
