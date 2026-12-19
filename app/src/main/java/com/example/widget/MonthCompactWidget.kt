package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/**
 * Widget 4x2 hiển thị lịch tháng nhỏ gọn:
 * - Bên trái: thẻ tóm tắt ngày hôm nay (dương lịch, tháng, âm lịch).
 * - Bên phải: lưới lịch tháng đầy đủ tô màu ngày tốt/xấu/hôm nay/sự kiện (*).
 */
class MonthCompactWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
        val config = WidgetPrefsRepo.getConfig(context, appWidgetId)
        val settings = entryPoint.settingsDataStore().settingsFlow.first()
        val today = LocalDate.now()
        val yearMonth = YearMonth.from(today)
        val todayInfo = entryPoint.calendarCache().getDayInfo(today)
        val monthDays = entryPoint.calendarCache().getMonthDays(yearMonth)
        val events = entryPoint.eventRepository().getAllOnce()
        val scoringEngine = entryPoint.dayScoringEngine()
        val eventRepo = entryPoint.eventRepository()

        val cells = monthDays.map { info ->
            val score = scoringEngine.scoreDay(info, settings.scoringWeights).overallScore
            val hasEvent = events.any { eventRepo.occursOnDate(it, info.solarDate) }
            Triple(info, score, hasEvent)
        }
        val firstOffset = (yearMonth.atDay(1).dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
        val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        provideContent {
            val accent = Color(config.accentHex)
            val mainText = widgetTextColor(config, isSysDark)
            val subText = widgetSubTextColor(config, isSysDark)
            val goodColor = Color(settings.goodDayColorHex)
            val badColor = Color(settings.badDayColorHex)
            val headerCellBg = widgetHeaderCellColor(config, isSysDark)
            val regularCellBg = widgetCellFillColor(config, isSysDark)
            val emptyCellBg = widgetEmptyCellColor(config, isSysDark)
            val cellBorder = widgetCellBorderColor(config, isSysDark)
            val hasGrid = config.showTableGrid

            GlanceGlassFrame(config = config, isSystemDark = isSysDark) {
                Row(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    // Left compact date summary block
                    Column(
                        modifier = GlanceModifier
                            .width(74.dp)
                            .background(ColorProvider(accent))
                            .clickable(openDateAction(context, today))
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Text(
                            text = "TH.${yearMonth.monthValue}",
                            style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.9f)), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${today.dayOfMonth}",
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${yearMonth.year}",
                            style = TextStyle(color = ColorProvider(Color.White.copy(alpha = 0.85f)), fontSize = 9.sp)
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = "Âm ${todayInfo.lunarDate.day}/${todayInfo.lunarDate.month}",
                            style = TextStyle(color = ColorProvider(Color.White), fontSize = 9.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    // Right full compact month grid with translucent table cells
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxHeight()
                            .let { m ->
                                if (hasGrid) m.background(ColorProvider(cellBorder)).padding(1.dp) else m
                            }
                    ) {
                        Row(modifier = GlanceModifier.fillMaxWidth()) {
                            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, d ->
                                Box(
                                    modifier = GlanceModifier
                                        .defaultWeight()
                                        .padding(1.dp)
                                ) {
                                    Box(
                                        modifier = GlanceModifier
                                            .fillMaxWidth()
                                            .background(ColorProvider(headerCellBg))
                                            .padding(vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = d,
                                            style = TextStyle(
                                                color = ColorProvider(if (idx >= 5) accent else subText),
                                                fontSize = 8.5f.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        val totalSlots = ((firstOffset + cells.size + 6) / 7) * 7
                        val rows = totalSlots / 7
                        for (r in 0 until rows) {
                            Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                                for (c in 0 until 7) {
                                    val slotIdx = r * 7 + c - firstOffset
                                    if (slotIdx !in cells.indices) {
                                        Box(
                                            modifier = GlanceModifier
                                                .defaultWeight()
                                                .fillMaxHeight()
                                                .padding(1.dp)
                                        ) {
                                            Box(
                                                modifier = GlanceModifier
                                                    .fillMaxSize()
                                                    .background(ColorProvider(emptyCellBg))
                                            ) {}
                                        }
                                    } else {
                                        val (info, score, hasEvent) = cells[slotIdx]
                                        val isToday = info.solarDate == today
                                        val cellBg = when {
                                            isToday -> accent
                                            score >= 75 -> widgetGoodCellColor(goodColor, config, isSysDark)
                                            score < 45 -> widgetBadCellColor(badColor, config, isSysDark)
                                            else -> regularCellBg
                                        }
                                        val textColor = when {
                                            isToday -> Color.White
                                            info.lunarDate.day == 1 -> accent
                                            else -> mainText
                                        }
                                        val marker = if (hasEvent) "*" else ""
                                        Box(
                                            modifier = GlanceModifier
                                                .defaultWeight()
                                                .fillMaxHeight()
                                                .padding(1.dp)
                                        ) {
                                            Box(
                                                modifier = GlanceModifier
                                                    .fillMaxSize()
                                                    .background(ColorProvider(cellBg))
                                                    .clickable(openDateAction(context, info.solarDate)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${info.solarDate.dayOfMonth}$marker",
                                                    style = TextStyle(
                                                        color = ColorProvider(textColor),
                                                        fontSize = 10.sp,
                                                        fontWeight = if (isToday || info.lunarDate.day == 1) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    maxLines = 1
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
        }
    }
}

class MonthCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthCompactWidget()
}
