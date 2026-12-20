package com.example.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SquareShape

enum class WidgetPreviewKind(val labelVi: String) {
    DAY("Ngày 2x2"),
    QUOTE("Ngày & Trâm ngôn 4x2"),
    MONTH("Lịch tháng 4x4"),
    MONTH_COMPACT("Lịch tháng 4x2"),
    MONTH_QUOTE_COMPACT("Lịch & Trâm ngôn 4x2"),
    PERSONAL("Điểm theo tuổi 4x2"),
    HOURS("Giờ Hoàng đạo 4x1"),
    EVENTS("Sự kiện sắp tới 4x2");

    companion object {
        fun fromProviderClass(className: String?): WidgetPreviewKind = when {
            className == null -> DAY
            className.contains("MonthQuoteCompact") -> MONTH_QUOTE_COMPACT
            className.contains("MonthCompact") -> MONTH_COMPACT
            className.contains("DayQuote") -> QUOTE
            className.contains("MonthGrid") -> MONTH
            className.contains("PersonalScore") -> PERSONAL
            className.contains("ZodiacHours") -> HOURS
            className.contains("UpcomingEvents") -> EVENTS
            else -> DAY
        }
    }
}

@Composable
fun WidgetLivePreviewCard(
    kind: WidgetPreviewKind,
    accentColor: Color,
    opacityPercent: Int,
    cellOpacityPercent: Int = 26,
    borderOpacityPercent: Int = 0,
    showTableGrid: Boolean = true,
    fontScale: Float,
    themeChoice: WidgetThemeChoice,
    cornerStyle: WidgetCornerStyle = WidgetCornerStyle.SQUARE,
    isSystemDark: Boolean,
    profileLabel: String?,
    quoteTopic: String,
    modifier: Modifier = Modifier
) {
    val resolved = resolveWidgetThemeColors(themeChoice, isSystemDark)
    val useDark = resolved.isDark
    val previewConfig = PerWidgetConfig(
        accentHex = 0xFF00ABA9,
        bgOpacityPercent = opacityPercent,
        cellOpacityPercent = cellOpacityPercent,
        borderOpacityPercent = borderOpacityPercent,
        showTableGrid = showTableGrid,
        fontScale = fontScale,
        themeChoice = themeChoice,
        cornerStyle = cornerStyle
    )
    val alpha = (opacityPercent / 100f).coerceIn(0.05f, 1.0f)
    val glassBg = resolved.bgBase.copy(alpha = alpha)
    val borderFactor = (borderOpacityPercent / 100f).coerceIn(0f, 1f)
    val borderColor = resolved.borderColor.copy(alpha = (resolved.borderColor.alpha * borderFactor * 1.6f).coerceIn(0f, 0.9f))
    val mainText = resolved.mainText
    val subText = resolved.subText
    val scale = fontScale.coerceIn(0.85f, 1.3f)
    val cardShape = androidx.compose.foundation.shape.RoundedCornerShape(cornerStyle.radiusDp.dp)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "XEM TRƯỚC · ${kind.labelVi.uppercase()}",
            style = MaterialTheme.typography.labelLarge,
            color = accentColor
        )

        // Atmospheric backdrop so glass transparency changes are immediately visible
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF071525), Color(0xFF0D2E3B), Color(0xFF14274E))
                    ),
                    shape = SquareShape
                )
                .border(1.dp, Color.White.copy(alpha = 0.14f), SquareShape)
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassBg, cardShape)
                    .then(
                        if (borderOpacityPercent > 0) Modifier.border(1.dp, borderColor, cardShape) else Modifier
                    )
                    .padding(12.dp)
            ) {
                when (kind) {
                    WidgetPreviewKind.DAY -> DayPreviewBody(accentColor, mainText, subText, scale)
                    WidgetPreviewKind.QUOTE -> QuotePreviewBody(accentColor, mainText, subText, scale, quoteTopic)
                    WidgetPreviewKind.MONTH -> MonthPreviewBody(accentColor, mainText, subText, previewConfig, isSystemDark)
                    WidgetPreviewKind.MONTH_COMPACT -> MonthCompactPreviewBody(accentColor, mainText, subText, previewConfig, isSystemDark)
                    WidgetPreviewKind.MONTH_QUOTE_COMPACT -> MonthQuoteCompactPreviewBody(accentColor, mainText, subText, previewConfig, isSystemDark)
                    WidgetPreviewKind.PERSONAL -> PersonalPreviewBody(accentColor, mainText, subText, scale, profileLabel)
                    WidgetPreviewKind.HOURS -> HoursPreviewBody(accentColor, mainText, subText, previewConfig, isSystemDark)
                    WidgetPreviewKind.EVENTS -> EventsPreviewBody(accentColor, mainText, subText, previewConfig, isSystemDark)
                }
            }
        }
    }
}

@Composable
private fun DayPreviewBody(accent: Color, mainText: Color, subText: Color, scale: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "THỨ BẢY",
                color = accent,
                fontSize = (11 * scale).sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "82đ",
                color = Color.White,
                fontSize = (11 * scale).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(accent, SquareShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Text(
            text = "19",
            color = mainText,
            fontSize = (38 * scale).sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tháng 12/2026",
            color = subText,
            fontSize = (11 * scale).sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Âm: 11/11 · Đinh Mùi",
            color = mainText,
            fontSize = (12 * scale).sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Ngày rất tốt",
            color = accent,
            fontSize = (11 * scale).sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun QuotePreviewBody(accent: Color, mainText: Color, subText: Color, scale: Float, quoteTopic: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(
            modifier = Modifier
                .background(accent, SquareShape)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("19", color = Color.White, fontSize = (28 * scale).sp, fontWeight = FontWeight.Bold)
            Text("Th.12", color = Color.White.copy(alpha = 0.9f), fontSize = (11 * scale).sp)
            Text("Âm 11/11", color = Color.White, fontSize = (11 * scale).sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (quoteTopic.isNotBlank()) {
                Text(
                    text = quoteTopic.uppercase(),
                    color = accent,
                    fontSize = (10 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "“Đi một ngày đàng, học một sàng khôn. Mỗi ngày bình an là một ngày đáng quý.”",
                color = mainText,
                fontSize = (12.5f * scale).sp,
                fontWeight = FontWeight.Medium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "— Tục ngữ Việt Nam",
                color = subText,
                fontSize = (11 * scale).sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MonthPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    previewConfig: PerWidgetConfig,
    isSystemDark: Boolean
) {
    val goodTint = widgetGoodCellColor(Color(0xFF10B981), previewConfig, isSystemDark)
    val badTint = widgetBadCellColor(Color(0xFFEF4444), previewConfig, isSystemDark)
    val regularCellBg = widgetCellFillColor(previewConfig, isSystemDark)
    val emptyCellBg = widgetEmptyCellColor(previewConfig, isSystemDark)
    val headerCellBg = widgetHeaderCellColor(previewConfig, isSystemDark)
    val sampleRows = listOf(
        listOf("" to "", "1" to "23", "2" to "24", "3" to "25", "4" to "26", "5" to "27", "6" to "28"),
        listOf("7" to "29", "8" to "30", "9" to "1/11*", "10" to "2", "11" to "3", "12" to "4", "13" to "5"),
        listOf("14" to "6", "15" to "7", "16" to "8", "17" to "9", "18" to "10", "19" to "11*", "20" to "12")
    )
    val goodSet = setOf("2", "4", "8", "10", "12", "15", "18")
    val badSet = setOf("5", "11", "14", "20")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("THÁNG 12/2026", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Box(Modifier.size(8.dp).background(Color(0xFF10B981), CircleShape))
            Text(" Tốt  ", color = subText, fontSize = 10.sp)
            Box(Modifier.size(8.dp).background(Color(0xFFEF4444), CircleShape))
            Text(" Xấu", color = subText, fontSize = 10.sp)
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, d ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(headerCellBg, SquareShape)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            d,
                            color = if (idx >= 5) accent else subText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            sampleRows.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    week.forEach { (solar, lunar) ->
                        val isToday = solar == "19"
                        val bg = when {
                            solar.isEmpty() -> emptyCellBg
                            isToday -> accent
                            solar in goodSet -> goodTint
                            solar in badSet -> badTint
                            else -> regularCellBg
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(bg, SquareShape)
                                .padding(vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(solar, color = if (isToday) Color.White else mainText, fontSize = 11.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium)
                            Text(lunar, color = if (isToday) Color.White.copy(alpha = 0.9f) else subText, fontSize = 8.5f.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCompactPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    previewConfig: PerWidgetConfig,
    isSystemDark: Boolean
) {
    val goodTint = widgetGoodCellColor(Color(0xFF10B981), previewConfig, isSystemDark)
    val badTint = widgetBadCellColor(Color(0xFFEF4444), previewConfig, isSystemDark)
    val regularCellBg = widgetCellFillColor(previewConfig, isSystemDark)
    val emptyCellBg = widgetEmptyCellColor(previewConfig, isSystemDark)
    val headerCellBg = widgetHeaderCellColor(previewConfig, isSystemDark)
    val goodSet = setOf("2", "4", "8", "10", "12", "15", "18", "21", "24", "27", "29")
    val badSet = setOf("5", "11", "14", "20", "26")
    val eventSet = setOf("9", "19", "25")
    val weeks = listOf(
        listOf("", "1", "2", "3", "4", "5", "6"),
        listOf("7", "8", "9", "10", "11", "12", "13"),
        listOf("14", "15", "16", "17", "18", "19", "20"),
        listOf("21", "22", "23", "24", "25", "26", "27"),
        listOf("28", "29", "30", "31", "", "", "")
    )
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(
            modifier = Modifier
                .width(74.dp)
                .background(accent, SquareShape)
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text("TH.12", color = Color.White.copy(alpha = 0.9f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("19", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("2026", color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Âm 11/11", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, d ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(headerCellBg, SquareShape)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            d,
                            color = if (idx >= 5) accent else subText,
                            fontSize = 8.5f.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            weeks.forEach { w ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    w.forEach { d ->
                        val isToday = d == "19"
                        val isFirstLunar = d == "9"
                        val bg = when {
                            d.isEmpty() -> emptyCellBg
                            isToday -> accent
                            d in goodSet -> goodTint
                            d in badSet -> badTint
                            else -> regularCellBg
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .background(bg, SquareShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (d in eventSet) "$d*" else d,
                                color = when {
                                    isToday -> Color.White
                                    isFirstLunar -> accent
                                    else -> mainText
                                },
                                fontSize = 9.5f.sp,
                                fontWeight = if (isToday || isFirstLunar) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthQuoteCompactPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    previewConfig: PerWidgetConfig,
    isSystemDark: Boolean
) {
    val goodTint = widgetGoodCellColor(Color(0xFF10B981), previewConfig, isSystemDark)
    val badTint = widgetBadCellColor(Color(0xFFEF4444), previewConfig, isSystemDark)
    val regularCellBg = widgetCellFillColor(previewConfig, isSystemDark)
    val emptyCellBg = widgetEmptyCellColor(previewConfig, isSystemDark)
    val headerCellBg = widgetHeaderCellColor(previewConfig, isSystemDark)
    val goodSet = setOf("2", "4", "8", "10", "12", "15", "18", "21", "24", "27", "29")
    val badSet = setOf("5", "11", "14", "20", "26")
    val eventSet = setOf("9", "19", "25")
    val weeks = listOf(
        listOf("", "1", "2", "3", "4", "5", "6"),
        listOf("7", "8", "9", "10", "11", "12", "13"),
        listOf("14", "15", "16", "17", "18", "19", "20"),
        listOf("21", "22", "23", "24", "25", "26", "27"),
        listOf("28", "29", "30", "31", "", "", "")
    )
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .width(64.dp)
                    .background(accent, SquareShape)
                    .padding(horizontal = 4.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text("TH.12", color = Color.White.copy(alpha = 0.9f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("19", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("2026", color = Color.White.copy(alpha = 0.85f), fontSize = 8.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Âm 11/11", color = Color.White, fontSize = 8.5f.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { idx, d ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(headerCellBg, SquareShape)
                                .padding(vertical = 1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                d,
                                color = if (idx >= 5) accent else subText,
                                fontSize = 7.5f.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                weeks.forEach { w ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        w.forEach { d ->
                            val isToday = d == "19"
                            val isFirstLunar = d == "9"
                            val bg = when {
                                d.isEmpty() -> emptyCellBg
                                isToday -> accent
                                d in goodSet -> goodTint
                                d in badSet -> badTint
                                else -> regularCellBg
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(17.dp)
                                    .background(bg, SquareShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (d in eventSet) "$d*" else d,
                                    color = when {
                                        isToday -> Color.White
                                        isFirstLunar -> accent
                                        else -> mainText
                                    },
                                    fontSize = 8.5f.sp,
                                    fontWeight = if (isToday || isFirstLunar) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerCellBg, SquareShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(13.dp)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "“Đi một ngày đàng, học một sàng khôn.” — Tục ngữ",
                color = mainText,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PersonalPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    scale: Float,
    profileLabel: String?
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(
            modifier = Modifier
                .background(accent, SquareShape)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("86đ", color = Color.White, fontSize = (22 * scale).sp, fontWeight = FontWeight.Bold)
            Text("Rất tốt", color = Color.White.copy(alpha = 0.95f), fontSize = (10 * scale).sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = profileLabel ?: "Minh Tuấn (Giáp Tuất)",
                color = accent,
                fontSize = (12 * scale).sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Giờ đẹp: Tý · Mão · Ngọ",
                color = mainText,
                fontSize = (11 * scale).sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = "Hợp tuổi, thuận lợi gặp gỡ và triển khai kế hoạch mới.",
                color = subText,
                fontSize = (10.5f * scale).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HoursPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    previewConfig: PerWidgetConfig,
    isSystemDark: Boolean
) {
    val badBg = widgetCellFillColor(previewConfig, isSystemDark)
    val items = listOf(
        "Tý" to true, "Sữ" to false, "Dầ" to true, "Mã" to true,
        "Th" to false, "Tỵ" to false, "Ng" to true, "Mù" to false,
        "Th" to true, "Dậ" to false, "Tu" to false, "Hợ" to true
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("12 CANH GIỜ · ĐINH MÙI", color = mainText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Text("Hoàng đạo / Hắc đạo", color = subText, fontSize = 10.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEach { (label, isGood) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isGood) accent else badBg, SquareShape)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (isGood) Color.White else subText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun EventsPreviewBody(
    accent: Color,
    mainText: Color,
    subText: Color,
    previewConfig: PerWidgetConfig,
    isSystemDark: Boolean
) {
    val rowBg = widgetCellFillColor(previewConfig, isSystemDark)
    val rows = listOf(
        "Giỗ Ông Nội" to "Còn 5 ngày",
        "Sinh nhật Minh Anh" to "Còn 12 ngày",
        "Mùng 1 tháng Chạp" to "Còn 19 ngày"
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("SỰ KIỆN SẮP TỚI", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        rows.forEachIndexed { idx, (title, remain) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg, SquareShape)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .background(accent.copy(alpha = if (idx == 0) 1f else 0.55f))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = mainText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = remain,
                    color = if (idx == 0) Color.White else accent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(if (idx == 0) accent else accent.copy(alpha = 0.16f), SquareShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
