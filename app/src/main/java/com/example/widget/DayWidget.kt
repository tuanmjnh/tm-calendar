package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

class DayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val settings = entryPoint.settingsDataStore().settingsFlow.first()
        val today = LocalDate.now()
        val dayInfo = entryPoint.calendarCache().getDayInfo(today)
        val score = entryPoint.dayScoringEngine().scoreDay(dayInfo, settings.scoringWeights)
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            DayWidgetContent(context, today, dayInfo.lunarDate.day, dayInfo.lunarDate.month, dayInfo.lunarDate.isLeap,
                dayInfo.dayCanChi.fullVi, score.overallScore, score.grade.labelVi, config, isSysDark)
        }
    }
}

@Composable
private fun DayWidgetContent(
    context: Context,
    today: LocalDate,
    lunarDay: Int,
    lunarMonth: Int,
    isLeap: Boolean,
    dayCanChi: String,
    score: Int,
    gradeLabel: String,
    config: PerWidgetConfig,
    isSysDark: Boolean
) {
    val accent = Color(config.accentHex)
    val mainText = widgetTextColor(config, isSysDark)
    val subText = widgetSubTextColor(config, isSysDark)
    val scale = config.fontScale.coerceIn(0.85f, 1.35f)
    val dow = today.dayOfWeek.getDisplayName(JavaTextStyle.FULL, Locale("vi", "VN"))

    GlanceGlassFrame(config = config, isSystemDark = isSysDark, onClick = openDateAction(context, today)) {
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                Text(
                    text = dow.uppercase(),
                    style = TextStyle(color = ColorProvider(accent), fontSize = (11 * scale).sp, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = " ${score}đ ",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = (11 * scale).sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.background(ColorProvider(accent)).padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            Text(
                text = today.dayOfMonth.toString(),
                style = TextStyle(color = ColorProvider(mainText), fontSize = (38 * scale).sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Tháng ${today.monthValue}/${today.year}",
                style = TextStyle(color = ColorProvider(subText), fontSize = (11 * scale).sp)
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "Âm: $lunarDay/$lunarMonth${if (isLeap) "N" else ""} · $dayCanChi",
                style = TextStyle(color = ColorProvider(mainText), fontSize = (12 * scale).sp, fontWeight = FontWeight.Medium),
                maxLines = 1
            )
            Text(
                text = gradeLabel,
                style = TextStyle(color = ColorProvider(accent), fontSize = (11 * scale).sp)
            )
        }
    }
}

class DayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DayWidget()
}
