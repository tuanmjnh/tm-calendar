package com.example.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroHeaderBar
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.SquarePillTag
import com.example.ui.components.ZodiacHoursGrid
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor
import com.example.ui.theme.readableOnSurface
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    onOpenDayDetail: (Long) -> Unit,
    onOpenScoreBreakdown: (Long) -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenFinder: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val clipboard = LocalClipboardManager.current

    if (state.isLoading || state.dayInfo == null || state.dayScore == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = config.accent)
        }
        return
    }

    val dayInfo = state.dayInfo!!
    val score = state.dayScore!!
    val showHanNom = state.settings.showHanNom
    val simpleMode = state.settings.simpleMode
    val epochDay = dayInfo.solarDate.toEpochDay()
    val dow = dayInfo.solarDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("vi", "VN"))
        .replaceFirstChar { it.uppercase() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetroHeaderBar(
                title = "HÔM NAY",
                subtitle = if (simpleMode) "Chế độ Đơn giản · Chữ lớn dễ đọc" else "Lịch Âm – Dương song song",
                trailing = {
                    if (!simpleMode) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onOpenConverter,
                                modifier = Modifier.testTag("today_converter_button")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "Đổi ngày Âm Dương")
                            }
                            IconButton(
                                onClick = onOpenProfiles,
                                modifier = Modifier.testTag("today_profiles_button")
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Hồ sơ tuổi")
                            }
                        }
                    }
                }
            )

            // Live Tile chính: Dương lịch lớn + Âm lịch + Can Chi + Điểm ngày
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_hero_tile"),
                borderColor = config.accent,
                borderWidth = 1.5.dp,
                onClick = { onOpenDayDetail(epochDay) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$dow · Tháng ${dayInfo.solarDate.monthValue}/${dayInfo.solarDate.year}",
                                style = MaterialTheme.typography.titleMedium,
                                color = config.accent.readableOnSurface(config.isDark)
                            )
                            Text(
                                text = dayInfo.solarDate.dayOfMonth.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (dayInfo.holidays.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    dayInfo.holidays.forEach { h ->
                                        SquarePillTag(text = h.name, color = config.holidayColor)
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .background(config.accent.copy(alpha = 0.16f), SquareShape)
                                .border(1.dp, config.accent, SquareShape)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "ÂM LỊCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = config.accent
                            )
                            Text(
                                text = "${dayInfo.lunarDate.day}/${dayInfo.lunarDate.month}" +
                                    if (dayInfo.lunarDate.isLeap) " N" else "",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Năm ${dayInfo.yearCanChi.display(showHanNom)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (dayInfo.isRam || dayInfo.isMungMot) {
                                Spacer(modifier = Modifier.height(4.dp))
                                SquarePillTag(
                                    text = if (dayInfo.isMungMot) "Mùng 1" else "Ngày Rằm",
                                    color = config.holidayColor
                                )
                            }
                        }
                    }

                    // Dải thông tin Can Chi & Tiết Khí
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SquarePillTag("Ngày ${dayInfo.dayCanChi.display(showHanNom)}", config.accent)
                        SquarePillTag("Tháng ${dayInfo.monthCanChi.display(showHanNom)}", config.secondaryAccent)
                        SquarePillTag("Tiết ${dayInfo.tietKhi.nameVi}", MaterialTheme.colorScheme.onSurfaceVariant)
                        SquarePillTag(dayInfo.dayType.labelVi, config.goodDayColor)
                    }

                    ScoreProgressBar(score = score.overallScore, grade = score.grade)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onOpenScoreBreakdown(epochDay) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Vì sao hôm nay được ${score.overallScore} điểm?",
                            style = MaterialTheme.typography.labelLarge,
                            color = config.accent.readableOnSurface(config.isDark)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Xem giải thích điểm",
                            tint = config.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (simpleMode) {
                // Chế độ Đơn giản: Chữ lớn, ít tile, tương phản cao cho người lớn tuổi
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("VIỆC NÊN LÀM HÔM NAY", style = MaterialTheme.typography.titleMedium, color = config.goodDayColor)
                        Text(
                            score.shouldDo.joinToString(" · "),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("NÊN TRÁNH", style = MaterialTheme.typography.titleMedium, color = config.badDayColor)
                        Text(
                            score.shouldAvoid.joinToString(" · "),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("GIỜ HOÀNG ĐẠO", style = MaterialTheme.typography.titleMedium, color = config.accent)
                        val goodHours = dayInfo.zodiacHours.filter { it.isHoangDao }
                            .joinToString(" · ") { "${it.chi.vi} (${it.chi.timeRange})" }
                        Text(goodHours, style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                // Bố cục 2 cột trên Tablet / màn rộng, 1 cột trên điện thoại
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PersonalAgeTile(state, onOpenProfiles, viewModel::switchProfile)
                            ShouldAvoidTile(score.shouldDo, score.shouldAvoid, onOpenDayDetail, epochDay)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ZodiacHoursTile(dayInfo.zodiacHours)
                            CountdownTile(state.countdowns)
                        }
                    }
                } else {
                    PersonalAgeTile(state, onOpenProfiles, viewModel::switchProfile)
                    ZodiacHoursTile(dayInfo.zodiacHours)
                    ShouldAvoidTile(score.shouldDo, score.shouldAvoid, onOpenDayDetail, epochDay)
                    CountdownTile(state.countdowns)
                }

                // Lối tắt Metro Action Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetroActionTile(
                        title = "Tìm ngày tốt",
                        subtitle = "Theo mục đích & tuổi",
                        icon = Icons.Default.Search,
                        accentColor = config.accent,
                        onClick = onOpenFinder,
                        modifier = Modifier.weight(1f)
                    )
                    MetroActionTile(
                        title = "Chi tiết ngày",
                        subtitle = "Trực ${score.truc.name} · Sao ${score.tu.name}",
                        icon = Icons.Default.CalendarToday,
                        accentColor = config.secondaryAccent,
                        onClick = { onOpenDayDetail(epochDay) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tile Trâm ngôn hằng ngày
            state.todayQuote?.let { quote ->
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_quote_tile"),
                    onClick = onOpenQuotes
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FormatQuote, contentDescription = null, tint = config.accent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TRÂM NGÔN · ${quote.topic.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = config.accent,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.nextQuote() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Đổi câu khác")
                            }
                            IconButton(onClick = { viewModel.toggleQuoteFavorite(quote) }) {
                                Icon(
                                    imageVector = if (quote.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Yêu thích",
                                    tint = if (quote.isFavorite) config.badDayColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString("\"${quote.text}\" — ${quote.author}"))
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Sao chép")
                            }
                        }
                        Text(
                            text = "“${quote.text}”",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "— ${quote.author}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalAgeTile(
    state: TodayUiState,
    onOpenProfiles: () -> Unit,
    onSwitchProfile: (Long) -> Unit
) {
    val config = LocalAppThemeConfig.current
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MetroSectionHeader(
                title = "Điểm theo tuổi",
                actionLabel = if (state.profiles.isEmpty()) "Tạo hồ sơ" else "Quản lý",
                onActionClick = onOpenProfiles
            )
            if (state.profiles.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.profiles.forEach { p ->
                        val active = p.id == state.activeProfile?.id
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    SquareShape
                                )
                                .border(1.dp, if (active) config.accent else MaterialTheme.colorScheme.outline, SquareShape)
                                .clickable { onSwitchProfile(p.id) }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${p.name} (${p.yearCanChi.fullVi})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            val personal = state.personalResult
            if (personal != null) {
                ScoreProgressBar(score = personal.personalScore, grade = personal.grade)
                Text(
                    text = personal.recommendationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = "Thêm năm sinh hoặc ngày sinh của bạn và người thân để xem độ hợp xung và gợi ý việc nên làm riêng theo tuổi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ZodiacHoursTile(hours: List<com.example.core.calendar.ZodiacHour>) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MetroSectionHeader(title = "Giờ Hoàng đạo (12 canh giờ)")
            ZodiacHoursGrid(hours = hours)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShouldAvoidTile(
    shouldDo: List<String>,
    shouldAvoid: List<String>,
    onOpenDayDetail: (Long) -> Unit,
    epochDay: Long
) {
    val config = LocalAppThemeConfig.current
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onOpenDayDetail(epochDay) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MetroSectionHeader(title = "Việc nên làm & cần tránh")
            Text("Nên làm:", style = MaterialTheme.typography.labelLarge, color = config.goodDayColor)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                shouldDo.forEach { SquarePillTag(it, config.goodDayColor) }
            }
            Text("Nên hạn chế:", style = MaterialTheme.typography.labelLarge, color = config.badDayColor)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                shouldAvoid.forEach { SquarePillTag(it, config.badDayColor) }
            }
        }
    }
}

@Composable
private fun CountdownTile(countdowns: List<com.example.core.calendar.CountdownItem>) {
    val config = LocalAppThemeConfig.current
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetroSectionHeader(title = "Đếm ngược ngày lễ & Tết")
            countdowns.forEach { c ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.25f), SquareShape)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(c.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = if (c.daysRemaining == 0L) "Hôm nay" else "Còn ${c.daysRemaining} ngày",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (c.isMajor) config.holidayColor else config.accent
                    )
                }
            }
        }
    }
}
