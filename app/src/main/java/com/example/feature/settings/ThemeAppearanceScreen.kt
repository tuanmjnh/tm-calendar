package com.example.feature.settings

import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.scoring.DayScoreGrade
import com.example.data.local.prefs.AppUiStyle
import com.example.data.local.prefs.CornerRadiusStyle
import com.example.data.local.prefs.PageTransitionStyle
import com.example.data.local.prefs.ThemeMode
import com.example.data.local.prefs.ThemePresetId
import com.example.ui.components.BuiltinWallpaperOption
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.ScoreProgressBar
import com.example.ui.components.builtinWallpaperOptions
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.MetroPalette
import com.example.ui.theme.contrastTextColor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAppearanceScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val config = LocalAppThemeConfig.current
    val context = LocalContext.current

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
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("theme_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Text("GIAO DIỆN & PHONG CÁCH", style = MaterialTheme.typography.headlineSmall)
        }

        // Thẻ xem trước trực tiếp
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_live_preview"),
            borderColor = config.accent,
            borderWidth = settings.borderWidthDp.coerceAtLeast(1.0f).dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("XEM TRƯỚC TRỰC TIẾP", style = MaterialTheme.typography.labelLarge, color = config.accent)
                    Text(
                        "${settings.uiStyle.labelVi} · ${settings.cardCornerRadiusDp}dp",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("19", style = MaterialTheme.typography.displayMedium)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Âm 11/11 · Đinh Mùi", style = MaterialTheme.typography.titleMedium, color = config.accent)
                        Text(
                            "Viền ${"%.2f".format(settings.borderWidthDp)}dp · Đục ${settings.glassOpacityPercent}% · Sáng ${settings.glassHighlightPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                ScoreProgressBar(score = 84, grade = DayScoreGrade.RAT_TOT)
            }
        }

        // 5 Phong cách giao diện (Linear Glass, Bento UI, Metro, Material, Editorial)
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Phong cách giao diện (${AppUiStyle.entries.size} kiểu)")
                for (row in AppUiStyle.entries.chunked(2)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { style ->
                            val selected = settings.uiStyle == style
                            val previewShape = RoundedCornerShape(style.defaultCardRadiusDp.dp)
                            val fg = if (selected) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            val subFg = if (selected) fg.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(config.controlShape)
                                    .background(
                                        if (selected) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        config.controlShape
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        shape = config.controlShape
                                    )
                                    .clickable { viewModel.setUiStyle(style) }
                                    .padding(10.dp)
                                    .testTag("ui_style_${style.name.lowercase()}"),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Mini card swatch demonstrating corner radius & specular hairline
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                        .clip(previewShape)
                                        .background(
                                            if (selected) fg.copy(alpha = 0.20f) else config.bgBottom.copy(alpha = 0.70f),
                                            previewShape
                                        )
                                        .border(
                                            style.defaultBorderWidthDp.coerceAtLeast(0.75f).dp,
                                            if (selected) fg.copy(alpha = 0.70f) else Color.White.copy(alpha = 0.35f),
                                            previewShape
                                        )
                                ) {
                                    if (style == AppUiStyle.LINEAR_GLASS || style == AppUiStyle.BENTO_UI) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .align(Alignment.TopCenter)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color.Transparent, Color.White.copy(alpha = 0.7f), Color.Transparent)
                                                    )
                                                )
                                        )
                                    } else if (style == AppUiStyle.EDITORIAL_PAPER) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .align(Alignment.TopCenter)
                                                .background(config.accent)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        style.labelVi,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = fg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Đang chọn",
                                            tint = fg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    style.descriptionVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subFg,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text("Chọn nhanh kiểu bo góc", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CornerRadiusStyle.entries.forEach { radius ->
                        val active = settings.cornerRadiusStyle == radius &&
                            settings.cardCornerRadiusDp == radius.cardRadiusDp
                        val boxShape = RoundedCornerShape(radius.controlRadiusDp.dp)
                        val fg = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(boxShape)
                                .background(
                                    if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    boxShape
                                )
                                .border(
                                    1.dp,
                                    if (active) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    boxShape
                                )
                                .clickable { viewModel.setCornerRadiusStyle(radius) }
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .border(1.8.dp, fg, RoundedCornerShape((radius.controlRadiusDp * 0.55f).dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = radius.labelVi,
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Tuỳ chỉnh thông số trực tiếp theo giá trị số
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetroSectionHeader(title = "Tuỳ chỉnh thông số")
                    TextButton(
                        onClick = { viewModel.setUiStyle(settings.uiStyle) },
                        modifier = Modifier.testTag("reset_style_params_button")
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Đặt lại theo phong cách",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Đặt lại")
                    }
                }

                LabeledSlider(
                    label = "Bo góc thẻ",
                    valueLabel = "${settings.cardCornerRadiusDp} dp",
                    value = settings.cardCornerRadiusDp.toFloat(),
                    range = 0f..28f,
                    onValueChange = { viewModel.setCardCornerRadius(it.roundToInt()) },
                    testTag = "slider_card_radius"
                )
                LabeledSlider(
                    label = "Bo góc nút / ô",
                    valueLabel = "${settings.controlCornerRadiusDp} dp",
                    value = settings.controlCornerRadiusDp.toFloat(),
                    range = 0f..24f,
                    onValueChange = { viewModel.setControlCornerRadius(it.roundToInt()) },
                    testTag = "slider_control_radius"
                )
                LabeledSlider(
                    label = "Độ dày viền",
                    valueLabel = "${"%.2f".format(settings.borderWidthDp)} dp",
                    value = settings.borderWidthDp,
                    range = 0f..2.5f,
                    onValueChange = { viewModel.setBorderWidth((it * 20f).roundToInt() / 20f) },
                    testTag = "slider_border_width"
                )
                LabeledSlider(
                    label = "Độ đậm viền",
                    valueLabel = "${settings.borderOpacityPercent}%",
                    value = settings.borderOpacityPercent.toFloat(),
                    range = 0f..70f,
                    onValueChange = { viewModel.setBorderOpacity(it.roundToInt()) },
                    testTag = "slider_border_opacity"
                )
                LabeledSlider(
                    label = "Độ sáng viền kính (Highlight)",
                    valueLabel = "${settings.glassHighlightPercent}%",
                    value = settings.glassHighlightPercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { viewModel.setGlassHighlight(it.roundToInt()) },
                    testTag = "slider_glass_highlight"
                )
                LabeledSlider(
                    label = "Độ đục / Trong suốt nền thẻ",
                    valueLabel = "Đục ${settings.glassOpacityPercent}% · Trong ${100 - settings.glassOpacityPercent}%",
                    value = settings.glassOpacityPercent.toFloat(),
                    range = 5f..95f,
                    onValueChange = { viewModel.setGlassOpacity(it.roundToInt()) },
                    testTag = "slider_glass_opacity"
                )
            }
        }

        // Hiệu ứng chuyển trang & tốc độ
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Hiệu ứng chuyển trang")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PageTransitionStyle.entries.forEach { transition ->
                        val active = settings.pageTransitionStyle == transition
                        val fg = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(config.controlShape)
                                .background(
                                    if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    config.controlShape
                                )
                                .border(
                                    1.dp,
                                    if (active) config.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    config.controlShape
                                )
                                .clickable { viewModel.setPageTransitionStyle(transition) }
                                .padding(horizontal = 14.dp)
                                .testTag("transition_${transition.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = transition.labelVi,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
                LabeledSlider(
                    label = "Thời lượng chuyển trang",
                    valueLabel = "${settings.transitionDurationMs} ms",
                    value = settings.transitionDurationMs.toFloat(),
                    range = 80f..360f,
                    onValueChange = { viewModel.setTransitionDuration((it / 10f).roundToInt() * 10) },
                    testTag = "slider_transition_duration"
                )
                if (settings.reduceMotion) {
                    Text(
                        "Đang bật Giảm chuyển động trong Cài đặt — chuyển trang sẽ tạm tắt hiệu ứng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Thư viện ảnh nền mẫu + Tự tải ảnh (Photo Picker)
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Thư viện ảnh nền & Tự tải ảnh")
                for (row in builtinWallpaperOptions.chunked(3)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { option ->
                            val selected = settings.customBackgroundUri == option.uri
                            WallpaperThumbnailCard(
                                option = option,
                                selected = selected,
                                accentColor = config.accent,
                                bgTop = config.bgTop,
                                bgBottom = config.bgBottom,
                                shape = config.controlShape,
                                onClick = { viewModel.setCustomBackgroundUri(option.uri) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Đổi sắc nền theo Tiết khí / Mùa", modifier = Modifier.weight(1f))
                    Switch(checked = settings.useSeasonalBackground, onCheckedChange = viewModel::setSeasonalBackground)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = config.controlShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pick_custom_wallpaper_button")
                    ) {
                        Text("Chọn ảnh từ máy", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (!settings.customBackgroundUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { viewModel.setCustomBackgroundUri(null) },
                            shape = config.controlShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("clear_wallpaper_button")
                        ) {
                            Text("Xoá ảnh nền", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Chế độ Sáng / Tối / Tự động / AMOLED + Dynamic Color
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroSectionHeader(title = "Chế độ hiển thị (Dark & Light Mode)")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(config.controlShape)
                                .background(if (active) config.accent else MaterialTheme.colorScheme.surfaceVariant, config.controlShape)
                                .clickable { viewModel.setThemeMode(mode) }
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mode.labelVi,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) config.accent.contrastTextColor() else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                LabeledSlider(
                    label = "Độ mờ kính (tham chiếu widget)",
                    valueLabel = "${settings.glassBlurPercent}%",
                    value = settings.glassBlurPercent.toFloat(),
                    range = 0f..100f,
                    onValueChange = { viewModel.setGlassBlur(it.roundToInt()) },
                    testTag = "slider_glass_blur"
                )
            }
        }

        // 12 Theme Preset có sẵn
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetroSectionHeader(title = "Bộ giao diện (${ThemePresetId.entries.size} Theme Preset)")
                for (row in ThemePresetId.entries.chunked(2)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { preset ->
                            val selected = settings.presetId == preset
                            val accentColor = Color(preset.accentHex)
                            val fgColor = if (selected) accentColor.contrastTextColor() else MaterialTheme.colorScheme.onSurface
                            val subFgColor = if (selected) accentColor.contrastTextColor().copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(config.controlShape)
                                    .background(
                                        if (selected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        config.controlShape
                                    )
                                    .border(if (selected) 2.dp else 1.dp, accentColor, config.controlShape)
                                    .clickable { viewModel.applyPreset(preset) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .border(0.5.dp, Color.White.copy(alpha = 0.25f), config.controlShape)
                                ) {
                                    Box(modifier = Modifier.weight(2f).fillMaxSize().background(Color(preset.bgTopHex)))
                                    Box(modifier = Modifier.weight(2f).fillMaxSize().background(Color(preset.bgBottomHex)))
                                    Box(modifier = Modifier.weight(1.2f).fillMaxSize().background(accentColor))
                                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color(preset.secondaryAccentHex)))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        preset.displayNameVi,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = fgColor,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Đang chọn",
                                            tint = fgColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    preset.descriptionVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = subFgColor,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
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
                                .background(opt.color, config.controlShape)
                                .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent, config.controlShape)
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
                        shape = config.controlShape,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            runCatching {
                                val parsed = android.graphics.Color.parseColor(hexInput.trim())
                                viewModel.setAccentHex(parsed.toLong() and 0xFFFFFFFFL)
                            }
                        },
                        shape = config.controlShape,
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Áp dụng")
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
private fun LabeledSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = LocalAppThemeConfig.current.accent,
                fontWeight = FontWeight.SemiBold
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun WallpaperThumbnailCard(
    option: BuiltinWallpaperOption,
    selected: Boolean,
    accentColor: Color,
    bgTop: Color,
    bgBottom: Color,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val testKey = option.uri?.substringAfter("builtin:") ?: "default"
    Column(
        modifier = modifier
            .clip(shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("wallpaper_option_$testKey")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    when {
                        option.gradTop != null && option.gradBottom != null ->
                            Brush.verticalGradient(listOf(option.gradTop, option.gradBottom))
                        else -> Brush.verticalGradient(listOf(bgTop, bgBottom))
                    }
                )
        ) {
            if (option.drawableRes != null) {
                Image(
                    painter = painterResource(id = option.drawableRes),
                    contentDescription = option.labelVi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp)
                        .background(accentColor, RoundedCornerShape(percent = 50)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Đang chọn",
                        tint = accentColor.contrastTextColor(),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (selected) accentColor.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.labelVi,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DayColorRow(
    label: String,
    current: Color,
    onSelect: (Long) -> Unit
) {
    val config = LocalAppThemeConfig.current
    val quickSwatches = listOf(
        MetroPalette.Emerald,
        MetroPalette.Teal,
        MetroPalette.Cyan,
        MetroPalette.Amber,
        MetroPalette.Orange,
        MetroPalette.Red
    )
    val currentHexInt = current.toArgb()
    val currentHexLabel = "#%06X".format(0xFFFFFF and currentHexInt)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(current, config.controlShape)
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), config.controlShape)
            )
            Text(
                text = currentHexLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickSwatches.forEach { swatch ->
                val hex = swatch.toArgb().toLong() and 0xFFFFFFFFL
                val selected = (currentHexInt.toLong() and 0xFFFFFFFFL) == hex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(swatch, config.controlShape)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.14f),
                            shape = config.controlShape
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Đã chọn $label",
                            tint = swatch.contrastTextColor(),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
