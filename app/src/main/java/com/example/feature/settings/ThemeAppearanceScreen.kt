package com.example.feature.settings

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.prefs.ThemeMode
import com.example.data.local.prefs.ThemePresetId
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.ScoreProgressBar
import com.example.core.scoring.DayScoreGrade
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.MetroPalette
import com.example.ui.theme.SquareShape
import com.example.ui.theme.contrastTextColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAppearanceScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current

    // Bộ chọn màu tự do HSV + HEX
    val initialHsv = remember(settings.accentColorHex) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(settings.accentColorHex.toInt(), hsv)
        hsv
    }
    var hue by remember(settings.accentColorHex) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(settings.accentColorHex) { mutableFloatStateOf(initialHsv[1]) }
    var valV by remember(settings.accentColorHex) { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember(settings.accentColorHex) {
        mutableStateOf("#%06X".format(0xFFFFFF and settings.accentColorHex.toInt()))
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomBackgroundUri(uri.toString())
        }
    }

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
            Text("GIAO DIỆN METRO & KÍNH MỜ", style = MaterialTheme.typography.headlineSmall)
        }

        // Thẻ xem trước trực tiếp
        GlassSurface(
            modifier = Modifier.fillMaxWidth().testTag("theme_live_preview"),
            borderColor = config.accent,
            borderWidth = 1.5.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("XEM TRƯỚC TRỰC TIẾP", style = MaterialTheme.typography.labelLarge, color = config.accent)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("18", style = MaterialTheme.typography.displayMedium)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Âm 10/11 · Bính Ngọ", style = MaterialTheme.typography.titleMedium, color = config.accent)
                        Text("Độ mờ ${settings.glassBlurPercent}% · Trong ${settings.glassOpacityPercent}%", style = MaterialTheme.typography.bodySmall)
                    }
                }
                ScoreProgressBar(score = 84, grade = DayScoreGrade.RAT_TOT)
            }
        }

        // 6 Theme Preset có sẵn
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Bộ giao diện (Theme Preset)")
                for (row in ThemePresetId.entries.chunked(2)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { preset ->
                            val selected = settings.presetId == preset
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selected) Color(preset.accentHex) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        SquareShape
                                    )
                                    .border(1.dp, Color(preset.accentHex), SquareShape)
                                    .clickable { viewModel.applyPreset(preset) }
                                    .padding(10.dp)
                            ) {
                                Text(
                                    preset.displayNameVi,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color(preset.accentHex).contrastTextColor() else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    preset.descriptionVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) Color(preset.accentHex).contrastTextColor().copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Chế độ Sáng / Tối / Tự động / AMOLED + Dynamic Color
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Chế độ hiển thị & Kính mờ")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, SquareShape)
                                .clickable { viewModel.setThemeMode(mode) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mode.labelVi,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Material You (Dynamic Color)", modifier = Modifier.weight(1f))
                        Switch(checked = settings.useDynamicColor, onCheckedChange = viewModel::setDynamicColor)
                    }
                }

                Text("Độ mờ kính: ${settings.glassBlurPercent}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.glassBlurPercent.toFloat(),
                    onValueChange = { viewModel.setGlassBlur(it.toInt()) },
                    valueRange = 0f..100f
                )

                Text("Độ đục / Trong suốt lớp kính: ${settings.glassOpacityPercent}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.glassOpacityPercent.toFloat(),
                    onValueChange = { viewModel.setGlassOpacity(it.toInt()) },
                    valueRange = 5f..90f
                )
            }
        }

        // Bảng 20 màu Metro + Bộ chọn HSV/HEX tự do
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "20 Màu nhấn Metro & Tự chọn HEX/HSV")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetroPalette.allColors.forEach { opt ->
                        val hex = opt.color.toArgb().toLong() and 0xFFFFFFFFL
                        val selected = hex == settings.accentColorHex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(opt.color, SquareShape)
                                .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent, SquareShape)
                                .clickable { viewModel.setAccentHex(hex) }
                        )
                    }
                }

                Text("Tuỳ chỉnh màu tự do (HSV)", style = MaterialTheme.typography.labelLarge)
                Slider(value = hue, onValueChange = {
                    hue = it
                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valV))
                    viewModel.setAccentHex(argb.toLong() and 0xFFFFFFFFL)
                }, valueRange = 0f..360f)
                Slider(value = sat, onValueChange = {
                    sat = it
                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valV))
                    viewModel.setAccentHex(argb.toLong() and 0xFFFFFFFFL)
                }, valueRange = 0f..1f)
                Slider(value = valV, onValueChange = {
                    valV = it
                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, valV))
                    viewModel.setAccentHex(argb.toLong() and 0xFFFFFFFFL)
                }, valueRange = 0.2f..1f)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { hexInput = it },
                        label = { Text("Mã HEX (#RRGGBB)") },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            runCatching {
                                val parsed = android.graphics.Color.parseColor(hexInput.trim())
                                viewModel.setAccentHex(parsed.toLong() and 0xFFFFFFFFL)
                            }
                        },
                        shape = SquareShape,
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Áp dụng")
                    }
                }
            }
        }

        // Ảnh nền & màu ngày
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Nền ứng dụng (Photo Picker)")
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Đổi sắc nền theo Tiết khí / Mùa", modifier = Modifier.weight(1f))
                    Switch(checked = settings.useSeasonalBackground, onCheckedChange = viewModel::setSeasonalBackground)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = SquareShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Chọn ảnh từ máy")
                    }
                    if (!settings.customBackgroundUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { viewModel.setCustomBackgroundUri(null) },
                            shape = SquareShape,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Xoá ảnh nền")
                        }
                    }
                }
            }
        }

        // Màu tuỳ chỉnh cho ngày tốt / xấu / lễ
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Màu riêng theo loại ngày")
                DayColorRow("Ngày tốt", Color(settings.goodDayColorHex)) { viewModel.updateDayColor(goodHex = it) }
                DayColorRow("Ngày xấu", Color(settings.badDayColorHex)) { viewModel.updateDayColor(badHex = it) }
                DayColorRow("Cuối tuần", Color(settings.weekendColorHex)) { viewModel.updateDayColor(weekendHex = it) }
                DayColorRow("Ngày lễ", Color(settings.holidayColorHex)) { viewModel.updateDayColor(holidayHex = it) }
                DayColorRow("Hôm nay", Color(settings.todayColorHex)) { viewModel.updateDayColor(todayHex = it) }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DayColorRow(
    label: String,
    current: Color,
    onSelect: (Long) -> Unit
) {
    val quickSwatches = listOf(
        MetroPalette.Emerald,
        MetroPalette.Teal,
        MetroPalette.Cyan,
        MetroPalette.Amber,
        MetroPalette.Orange,
        MetroPalette.Red
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            quickSwatches.forEach { swatch ->
                val hex = swatch.toArgb().toLong() and 0xFFFFFFFFL
                val selected = (current.toArgb().toLong() and 0xFFFFFFFFL) == hex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(6.dp)
                        .background(swatch, SquareShape)
                        .border(if (selected) 2.dp else 0.dp, MaterialTheme.colorScheme.onSurface, SquareShape)
                        .clickable { onSelect(hex) }
                )
            }
        }
    }
}
