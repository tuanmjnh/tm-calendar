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

class ZodiacHoursWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val today = LocalDate.now()
        val dayInfo = entryPoint.calendarCache().getDayInfo(today)
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            val accent = Color(config.accentHex)
            val mainText = widgetTextColor(config, isSysDark)
            val subText = widgetSubTextColor(config, isSysDark)

            val cellBg = widgetCellFillColor(config, isSysDark)

            GlanceGlassFrame(config = config, isSystemDark = isSysDark, onClick = openDateAction(context, today)) {
                Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Text(
                        text = "12 CANH GIỜ · ${dayInfo.dayCanChi.fullVi.uppercase()}",
                        style = TextStyle(color = ColorProvider(mainText), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        dayInfo.zodiacHours.forEach { h ->
                            val bg = if (h.isHoangDao) accent else cellBg
                            val fg = if (h.isHoangDao) Color.White else subText
                            Column(
                                modifier = GlanceModifier.defaultWeight().padding(1.dp)
                            ) {
                                Column(
                                    modifier = GlanceModifier.fillMaxWidth().background(ColorProvider(bg)).padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                                ) {
                                    Text(
                                        text = h.chi.vi.take(2),
                                        style = TextStyle(color = ColorProvider(fg), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ZodiacHoursWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ZodiacHoursWidget()
}
