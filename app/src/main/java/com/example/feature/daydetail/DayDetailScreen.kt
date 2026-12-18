package com.example.feature.daydetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.feature.quotes.ShareCardHelper
import com.example.ui.components.CulturalReferenceBanner
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.SquarePillTag
import com.example.ui.components.ZodiacHoursGrid
import com.example.ui.components.scoreColor
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayDetailScreen(
    onBack: () -> Unit,
    onOpenScoreBreakdown: (Long) -> Unit,
    viewModel: DayDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current

    if (state.isLoading || state.dayInfo == null || state.dayScore == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = config.accent)
        }
        return
    }

    val info = state.dayInfo!!
    val score = state.dayScore!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${info.solarDate.dayOfMonth}/${info.solarDate.monthValue}/${info.solarDate.year}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${info.lunarDate.fullLabelVi} · ${info.dayCanChi.display(state.showHanNom)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.accent
                )
            }
            IconButton(onClick = {
                ShareCardHelper.shareDayCard(
                    context = context,
                    dayInfo = info,
                    score = score,
                    accentColor = config.accent
                )
            }) {
                Icon(Icons.Default.Share, contentDescription = "Chia sẻ thẻ ngày tốt")
            }
        }

        // Điểm tổng quát + nút giải thích minh bạch
        GlassSurface(modifier = Modifier.fillMaxWidth(), borderColor = config.accent) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScoreProgressBar(score = score.overallScore, grade = score.grade)
                Text(
                    text = "${info.dayType.labelVi} (${info.daySpiritName}) · Tiết ${info.tietKhi.nameVi}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Nạp âm: ${score.napAm.nameVi} (${score.napAm.nguHanh.vi}) · Tháng ${info.monthCanChi.display(state.showHanNom)} · Năm ${info.yearCanChi.display(state.showHanNom)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { onOpenScoreBreakdown(info.solarDate.toEpochDay()) },
                    shape = SquareShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("VÌ SAO NGÀY NÀY ĐƯỢC ${score.overallScore} ĐIỂM?")
                }
            }
        }

        // Điểm cá nhân hoá theo hồ sơ tuổi đang chọn
        state.personalResult?.let { personal ->
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetroSectionHeader(title = "Theo tuổi: ${personal.profile.name} (${personal.profile.yearCanChi.fullVi})")
                    ScoreProgressBar(score = personal.personalScore, grade = personal.grade)
                    Text(personal.recommendationText, style = MaterialTheme.typography.bodyMedium)
                    personal.compatibilityFactors.forEach { f ->
                        val color = if (f.isPositive) config.goodDayColor else config.badDayColor
                        Text(
                            text = "${if (f.delta >= 0) "+${f.delta}" else "${f.delta}"}đ · ${f.title}: ${f.detail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = color
                        )
                    }
                }
            }
        }

        // Trực, Tú, Hướng xuất hành
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Thần sát · Trực · Nhị thập bát tú")
                Text("• Trực ${score.truc.name}: Hợp ${score.truc.goodFor.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium)
                Text("• Nhị thập bát tú: Sao ${score.tu.name} (${score.tu.element}) — ${score.tu.summary}", style = MaterialTheme.typography.bodyMedium)
                Text("• Xuất hành: Hỷ thần ${score.directions.hyThan} · Tài thần ${score.directions.taiThan}", style = MaterialTheme.typography.bodyMedium, color = config.accent)
                Text("• Lưu ý Hạc thần: ${score.directions.hacThanNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Sao tốt / Sao xấu / Ngày kiêng kỵ
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Sao tốt · Sao xấu · Ngày kiêng kỵ")
                if (score.goodStars.isNotEmpty()) {
                    Text("Sao tốt:", style = MaterialTheme.typography.labelLarge, color = config.goodDayColor)
                    score.goodStars.forEach { s ->
                        Text("• ${s.name}: ${s.description}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (score.badStars.isNotEmpty()) {
                    Text("Sao xấu:", style = MaterialTheme.typography.labelLarge, color = config.badDayColor)
                    score.badStars.forEach { s ->
                        Text("• ${s.name}: ${s.description}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (score.tabooDays.isNotEmpty()) {
                    Text("Ngày kiêng kỵ:", style = MaterialTheme.typography.labelLarge, color = config.holidayColor)
                    score.tabooDays.forEach { t ->
                        Text("• ${t.name}: ${t.description}", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Text("Không phạm các ngày đại kỵ phổ biến (Tam Nương, Nguyệt Kỵ, Dương Công, Sát Chủ).", style = MaterialTheme.typography.bodySmall, color = config.goodDayColor)
                }
            }
        }

        // Bảng điểm theo từng mục đích
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Điểm theo từng mục đích")
                score.purposeScores.forEach { p ->
                    val c = scoreColor(p.score, config.goodDayColor, config.accent, config.badDayColor)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.25f), SquareShape)
                            .border(1.dp, c.copy(alpha = 0.35f), SquareShape)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.purpose.labelVi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(p.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.padding(4.dp))
                        SquarePillTag("${p.score}đ", c)
                    }
                }
            }
        }

        // 12 canh giờ
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "12 Canh giờ trong ngày")
                ZodiacHoursGrid(hours = info.zodiacHours)
            }
        }

        CulturalReferenceBanner()
    }
}
