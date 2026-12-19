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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PersonalScoreWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val settings = entryPoint.settingsDataStore().settingsFlow.first()
        val today = LocalDate.now()
        val dayInfo = entryPoint.calendarCache().getDayInfo(today)
        val dayScore = entryPoint.dayScoringEngine().scoreDay(dayInfo, settings.scoringWeights)

        val profiles = entryPoint.profileRepository().getAllOnce()
        val chosenProfile = profiles.firstOrNull { it.id == config.profileId }
            ?: profiles.firstOrNull { it.isDefault }
            ?: profiles.firstOrNull()

        val personal = chosenProfile?.let {
            entryPoint.compatibilityEngine().evaluateDayForProfile(dayInfo, dayScore, it)
        }
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            val accent = Color(config.accentHex)
            val mainText = widgetTextColor(config, isSysDark)
            val subText = widgetSubTextColor(config, isSysDark)
            val scale = config.fontScale.coerceIn(0.85f, 1.3f)

            val displayScore = personal?.personalScore ?: dayScore.overallScore
            val hours3 = (personal?.bestHoursForAge ?: dayInfo.zodiacHours.filter { it.isHoangDao }
                .map { "${it.chi.vi} (${it.chi.timeRange})" })
                .take(3)
                .joinToString(" · ") { it.substringBefore(" ") }
            val advice = personal?.recommendationText
                ?: "Nên: ${dayScore.shouldDo.take(2).joinToString(", ")}. Hãy tạo hồ sơ tuổi để xem điểm riêng."

            GlanceGlassFrame(config = config, isSystemDark = isSysDark, onClick = openDateAction(context, today)) {
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Column(
                        modifier = GlanceModifier.background(ColorProvider(accent)).padding(10.dp),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                    ) {
                        Text(
                            text = "${displayScore}đ",
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = personal?.grade?.labelVi ?: dayScore.grade.labelVi,
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = (10 * scale).sp)
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = chosenProfile?.let { "${it.name} (${it.yearCanChi.fullVi})" } ?: "Điểm chung hôm nay",
                            style = TextStyle(color = ColorProvider(accent), fontSize = (12 * scale).sp, fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            text = "Giờ đẹp: $hours3",
                            style = TextStyle(color = ColorProvider(mainText), fontSize = (11 * scale).sp, fontWeight = FontWeight.Medium),
                            maxLines = 1
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = advice,
                            style = TextStyle(color = ColorProvider(subText), fontSize = (11 * scale).sp),
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

class PersonalScoreWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PersonalScoreWidget()
}
