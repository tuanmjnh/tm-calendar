package com.example.feature.finder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.scoring.DayPurpose
import com.example.ui.components.CulturalReferenceBanner
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroHeaderBar
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.SquarePillTag
import com.example.ui.components.scoreColor
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoodDayFinderScreen(
    onOpenDayDetail: (Long) -> Unit,
    onOpenProfiles: () -> Unit,
    viewModel: GoodDayFinderViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetroHeaderBar(
            title = "TÌM NGÀY TỐT",
            subtitle = "Sắp xếp theo điểm mục đích và độ hợp tuổi"
        )

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Chọn mục đích", style = MaterialTheme.typography.titleSmall, color = config.accent)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayPurpose.entries.forEach { purpose ->
                        val selected = purpose == state.selectedPurpose
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    SquareShape
                                )
                                .border(1.dp, if (selected) config.accent else MaterialTheme.colorScheme.outline, SquareShape)
                                .clickable { viewModel.selectPurpose(purpose) }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                purpose.labelVi,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Text("2. Khoảng thời gian", style = MaterialTheme.typography.titleSmall, color = config.accent)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SearchRangeMonths.entries.forEach { r ->
                        val selected = r == state.selectedRange
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(
                                    if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    SquareShape
                                )
                                .clickable { viewModel.selectRange(r) }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                r.labelVi,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                MetroSectionHeader(
                    title = if (state.selectedPurpose == DayPurpose.CUOI_HOI) "3. Chọn tuổi (hỗ trợ 2 người)" else "3. Chọn hồ sơ tuổi",
                    actionLabel = "Hồ sơ",
                    onActionClick = onOpenProfiles
                )
                if (state.profiles.isEmpty()) {
                    Text(
                        "Chưa có hồ sơ tuổi — kết quả đang tính theo điểm chung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.profiles.forEach { p ->
                            val selected = p.id == state.primaryProfileId
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .background(if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                    .clickable { viewModel.selectPrimaryProfile(p.id) }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(p.name, color = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    if (state.selectedPurpose == DayPurpose.CUOI_HOI && state.profiles.size >= 2) {
                        Text("Hồ sơ phối ngẫu (tuỳ chọn):", style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .background(if (state.partnerProfileId == null) config.secondaryAccent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                    .clickable { viewModel.selectPartnerProfile(null) }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Chỉ 1 người", color = if (state.partnerProfileId == null) config.secondaryAccent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                            }
                            state.profiles.filter { it.id != state.primaryProfileId }.forEach { p ->
                                val selected = p.id == state.partnerProfileId
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .background(if (selected) config.secondaryAccent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                        .clickable { viewModel.selectPartnerProfile(p.id) }
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(p.name, color = if (selected) config.secondaryAccent.contrastTextColor() else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isSearching) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = config.accent)
            }
        } else {
            Text(
                text = "TOP ${state.results.size} NGÀY TỐT CHO ${state.selectedPurpose.labelVi.uppercase()}",
                style = MaterialTheme.typography.titleSmall,
                color = config.accent
            )
            state.results.forEachIndexed { idx, item ->
                val d = item.dayInfo.solarDate
                val l = item.dayInfo.lunarDate
                val color = scoreColor(item.combinedScore, config.goodDayColor, config.accent, config.badDayColor)
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (idx == 0) config.goodDayColor else null,
                    onClick = { onOpenDayDetail(d.toEpochDay()) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${idx + 1} · ${d.dayOfMonth}/${d.monthValue}/${d.year}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Âm ${l.day}/${l.month}${if (l.isLeap) "N" else ""} · ${item.dayInfo.dayCanChi.fullVi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = config.accent
                                )
                            }
                            SquarePillTag("${item.combinedScore}đ", color)
                        }
                        Text(item.note, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Giờ đẹp: ${item.bestHours.joinToString(" · ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        CulturalReferenceBanner()
    }
}
