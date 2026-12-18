package com.example.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroHeaderBar
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.LocalAppThemeConfig

@Composable
fun SettingsScreen(
    onOpenThemeAppearance: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetroHeaderBar(
            title = "CÀI ĐẶT",
            subtitle = "Preset hiện tại: ${settings.presetId.displayNameVi}"
        )

        SettingsNavTile(
            title = "Giao diện Metro & Kính mờ",
            subtitle = "20 màu Metro, chọn màu HEX/HSV, độ mờ kính, ảnh nền",
            icon = Icons.Default.Palette,
            onClick = onOpenThemeAppearance,
            modifier = Modifier.testTag("settings_theme_tile")
        )
        SettingsNavTile(
            title = "Hồ sơ tuổi gia đình",
            subtitle = "Thêm tuổi bản thân, vợ/chồng, con cái, cha mẹ",
            icon = Icons.Default.Person,
            onClick = onOpenProfiles
        )
        SettingsNavTile(
            title = "Kho trâm ngôn (369+ câu)",
            subtitle = "Yêu thích, chủ đề, thêm câu cá nhân",
            icon = Icons.Default.FormatQuote,
            onClick = onOpenQuotes
        )
        SettingsNavTile(
            title = "Đổi ngày Âm ⇄ Dương",
            subtitle = "Công cụ chuyển đổi hai chiều chính xác",
            icon = Icons.Default.SwapHoriz,
            onClick = onOpenConverter
        )

        // Trợ năng & Hiển thị
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Hiển thị & Trợ năng")
                SettingsToggleRow(
                    title = "Chế độ Đơn giản (Người lớn tuổi)",
                    subtitle = "Chữ to hơn, tối giản thông tin, tương phản cao",
                    checked = settings.simpleMode,
                    onCheckedChange = viewModel::setSimpleMode
                )
                SettingsToggleRow(
                    title = "Hiển thị chữ Hán Nôm cho Can Chi",
                    subtitle = "Ví dụ: Bính Ngọ (丙午)",
                    checked = settings.showHanNom,
                    onCheckedChange = viewModel::setShowHanNom
                )
                SettingsToggleRow(
                    title = "Giảm chuyển động (Reduce Motion)",
                    subtitle = "Tắt hiệu ứng trượt/chuyển cảnh nhanh",
                    checked = settings.reduceMotion,
                    onCheckedChange = viewModel::setReduceMotion
                )
                Text("Cỡ chữ (A-/A+): ${"%.0f".format(settings.fontScale * 100)}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.fontScale,
                    onValueChange = viewModel::setFontScale,
                    valueRange = 0.85f..1.40f
                )
            }
        }

        // Trọng số DayScoringEngine
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MetroSectionHeader(title = "Trọng số chấm điểm ngày")
                val w = settings.scoringWeights
                Text("• 12 Trực: ${w.trucWeight}", style = MaterialTheme.typography.bodySmall)
                Slider(value = w.trucWeight.toFloat(), onValueChange = { viewModel.updateScoringWeights(w.copy(trucWeight = it.toInt())) }, valueRange = 5f..45f)
                Text("• Nhị thập bát tú: ${w.tuWeight}", style = MaterialTheme.typography.bodySmall)
                Slider(value = w.tuWeight.toFloat(), onValueChange = { viewModel.updateScoringWeights(w.copy(tuWeight = it.toInt())) }, valueRange = 5f..40f)
                Text("• Ngày Hoàng/Hắc đạo: ${w.hoangDaoWeight}", style = MaterialTheme.typography.bodySmall)
                Slider(value = w.hoangDaoWeight.toFloat(), onValueChange = { viewModel.updateScoringWeights(w.copy(hoangDaoWeight = it.toInt())) }, valueRange = 5f..40f)
                Text("• Mức trừ ngày kiêng kỵ: ${w.tabooPenaltyWeight}", style = MaterialTheme.typography.bodySmall)
                Slider(value = w.tabooPenaltyWeight.toFloat(), onValueChange = { viewModel.updateScoringWeights(w.copy(tabooPenaltyWeight = it.toInt())) }, valueRange = 0f..30f)
            }
        }

        SettingsNavTile(
            title = "Sao lưu & Khôi phục JSON",
            subtitle = "Xuất/nhập dữ liệu hồ sơ, sự kiện & theme offline 100%",
            icon = Icons.Default.Backup,
            onClick = onOpenBackupRestore
        )
        SettingsNavTile(
            title = "Giới thiệu & Lưu ý văn hoá",
            subtitle = "Nguồn thuật toán Hồ Ngọc Đức, quyền riêng tư offline",
            icon = Icons.Default.Info,
            onClick = onOpenAbout
        )
    }
}

@Composable
private fun SettingsNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalAppThemeConfig.current
    GlassSurface(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = config.accent)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = config.accent)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
