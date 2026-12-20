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
 * Widget 4x2 Lịch tháng cân đối kèm dải Trâm ngôn phía dưới:
 * - Hàng trên: ô ngày hôm nay thu gọn bên trái (cân chiều cao) + lưới lịch tháng 7 cột ô bảng mờ bên phải.
 * - Hàng dưới: dải ngang toàn chiều rộng hiển thị câu Trâm ngôn mỗi ngày.
 */
class MonthQuoteCompactWidget : GlanceAppWidget() {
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

        val topics = if (config.quoteTopic.isNotBlank()) setOf(config.quoteTopic) else settings.favoriteQuoteTopics
        val quote = entryPoint.quoteRepository().getQuoteForDateOnce(today, settings.quoteDisplayMode, topics)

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
            val scale = config.fontScale.coerceIn(0.85f, 1.2f)

            GlanceGlassFrame(config = config, isSystemDark = isSysDark) {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    // Balanced top row: compact left date block + right 7-column month grid
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Column(
                            modifier = GlanceModifier
                                .width(64.dp)
                                .fillMaxHeight()
                                .background(ColorProvider(accent))
                                .clickable(openDateAction(context, today))
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            Text(
                                text = "TH.${yearMonth.monthValue}",
                                style = TextStyle(
                                    color = ColorProvider(Color.White.copy(alpha = 0.9f)),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "${today.dayOfMonth}",
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "${yearMonth.year}",
                                style = TextStyle(
                                    color = ColorProvider(Color.White.copy(alpha = 0.85f)),
                                    fontSize = 8.sp
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = "Âm ${todayInfo.lunarDate.day}/${todayInfo.lunarDate.month}",
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 8.5f.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(6.dp))

                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxHeight()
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
                                                .padding(vertical = 1.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = d,
                                                style = TextStyle(
                                                    color = ColorProvider(if (idx >= 5) accent else subText),
                                                    fontSize = 7.5f.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                maxLines = 1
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
                                                            fontSize = 8.5f.sp,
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

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    // Full-width balanced quote strip underneath left summary + right calendar
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(ColorProvider(headerCellBg))
                            .clickable(openDateAction(context, today))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .width(2.5.dp)
                                .height(13.dp)
                                .background(ColorProvider(accent))
                        ) {}
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = "“${quote.text}” — ${quote.author}",
                            style = TextStyle(
                                color = ColorProvider(mainText),
                                fontSize = (9.0f * scale).sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                    }
                }
            }
        }
    }
}

class MonthQuoteCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthQuoteCompactWidget()
}
