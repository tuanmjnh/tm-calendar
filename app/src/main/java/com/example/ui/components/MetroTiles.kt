package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.calendar.ZodiacHour
import com.example.core.scoring.DayScoreGrade
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import com.example.ui.theme.readableOnSurface

@Composable
fun MetroSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ScoreProgressBar(
    score: Int,
    grade: DayScoreGrade,
    modifier: Modifier = Modifier
) {
    val config = LocalAppThemeConfig.current
    val barColor = scoreColor(score, config.goodDayColor, config.accent, config.badDayColor)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = grade.labelVi.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = barColor.readableOnSurface(config.isDark)
            )
            Text(
                text = "$score / 100 điểm",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f), config.pillShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((score / 100f).coerceIn(0.04f, 1f))
                    .height(8.dp)
                    .background(barColor, config.pillShape)
            )
        }
    }
}

fun scoreColor(score: Int, good: Color, neutral: Color, bad: Color): Color = when {
    score >= 70 -> good
    score >= 48 -> neutral
    else -> bad
}

@Composable
fun MetroActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalAppThemeConfig.current
    val fg = accentColor.contrastTextColor()
    val tileShape = config.cardShape
    Box(
        modifier = modifier
            .background(accentColor, tileShape)
            .border(1.dp, Color.White.copy(alpha = 0.28f), tileShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = fg,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ZodiacHoursGrid(
    hours: List<ZodiacHour>,
    modifier: Modifier = Modifier
) {
    val config = LocalAppThemeConfig.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in hours.chunked(4)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { h ->
                    val accentReadable = config.accent.readableOnSurface(config.isDark)
                    val bg = if (h.isHoangDao) config.accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                    val border = if (h.isHoangDao) accentReadable else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(bg, config.controlShape)
                            .border(1.dp, border, config.controlShape)
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .semantics {
                                contentDescription = "Giờ ${h.chi.vi} ${h.chi.timeRange}, ${if (h.isHoangDao) "Hoàng đạo" else "Hắc đạo"}"
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = h.chi.vi,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (h.isHoangDao) accentReadable else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = h.chi.timeRange.substringBefore("–"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CulturalReferenceBanner(modifier: Modifier = Modifier) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    ) {
        Text(
            text = "Lưu ý: Thông tin ngày tốt/xấu, Trực, Tú, sao và hạn tuổi được tổng hợp theo lịch pháp dân gian Việt Nam, chỉ mang tính văn hoá – tham khảo, không thay thế quyết định thực tế.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SquarePillTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val config = LocalAppThemeConfig.current
    val readable = color.readableOnSurface(config.isDark)
    val shape = config.pillShape
    Box(
        modifier = modifier
            .background(color.copy(alpha = if (config.isDark) 0.22f else 0.16f), shape)
            .border(1.dp, readable, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = readable,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MetroHeaderBar(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}
