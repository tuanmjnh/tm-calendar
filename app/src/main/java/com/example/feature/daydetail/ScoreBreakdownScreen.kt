package com.example.feature.daydetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CulturalReferenceBanner
import com.example.ui.components.GlassSurface
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.SquarePillTag
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.SquareShape

@Composable
fun ScoreBreakdownScreen(
    onBack: () -> Unit,
    viewModel: DayDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current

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
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Column {
                Text("VÌ SAO ĐƯỢC ${score.overallScore} ĐIỂM?", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${info.solarDate.dayOfMonth}/${info.solarDate.monthValue}/${info.solarDate.year} · Âm ${info.lunarDate.day}/${info.lunarDate.month}",
                    style = MaterialTheme.typography.bodySmall,
                    color = config.accent
                )
            }
        }

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreProgressBar(score = score.overallScore, grade = score.grade)
                Text(
                    text = "Mốc trung tính là 55 điểm. Các yếu tố lịch pháp bên dưới cộng hoặc trừ theo trọng số cấu hình trong Cài đặt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        score.factors.forEach { f ->
            val factorColor = when {
                f.delta > 0 -> config.goodDayColor
                f.delta < 0 -> config.badDayColor
                else -> config.accent
            }
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                borderColor = factorColor.copy(alpha = 0.6f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(f.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = factorColor)
                            Text(f.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        SquarePillTag(
                            text = if (f.delta >= 0) "+${f.delta}đ" else "${f.delta}đ",
                            color = factorColor
                        )
                    }
                    Text(f.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        CulturalReferenceBanner()
    }
}
