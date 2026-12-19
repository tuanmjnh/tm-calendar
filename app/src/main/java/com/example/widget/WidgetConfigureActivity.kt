package com.example.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.core.scoring.AgeProfileDomain
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.data.repository.ProfileRepository
import com.example.data.repository.QuoteRepository
import com.example.ui.components.GlassSurface
import com.example.ui.components.MetroGlassBackground
import com.example.ui.theme.LichVietTheme
import com.example.ui.theme.MetroPalette
import com.example.ui.theme.SquareShape
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WidgetConfigureActivity : ComponentActivity() {

    @Inject lateinit var settingsDataStore: SettingsDataStore
    @Inject lateinit var profileRepository: ProfileRepository
    @Inject lateinit var quoteRepository: QuoteRepository

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setResult(Activity.RESULT_CANCELED)

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val providerClass = AppWidgetManager.getInstance(this)
            .getAppWidgetInfo(appWidgetId)?.provider?.className
        val previewKind = WidgetPreviewKind.fromProviderClass(providerClass)

        setContent {
            val scope = rememberCoroutineScope()
            val isSysDark = isSystemInDarkTheme()
            var appSettings by remember { mutableStateOf(ThemeAndAppSettings()) }
            var profiles by remember { mutableStateOf<List<AgeProfileDomain>>(emptyList()) }
            var accentHex by remember { mutableLongStateOf(MetroPalette.Teal.toArgb().toLong() and 0xFFFFFFFFL) }
            var opacityPercent by remember { mutableIntStateOf(78) }
            var cellOpacityPercent by remember { mutableIntStateOf(26) }
            var borderOpacityPercent by remember { mutableIntStateOf(35) }
            var showTableGrid by remember { mutableStateOf(true) }
            var fontScale by remember { mutableFloatStateOf(1.0f) }
            var themeChoice by remember { mutableStateOf(WidgetThemeChoice.DARK) }
            var cornerStyle by remember { mutableStateOf(WidgetCornerStyle.SQUARE) }
            var selectedProfileId by remember { mutableStateOf<Long?>(null) }
            var selectedTopic by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                appSettings = settingsDataStore.settingsFlow.first()
                profiles = profileRepository.getAllOnce()
                val existing = WidgetPrefsRepo.getConfig(this@WidgetConfigureActivity, appWidgetId)
                accentHex = existing.accentHex
                opacityPercent = existing.bgOpacityPercent
                cellOpacityPercent = existing.cellOpacityPercent
                borderOpacityPercent = existing.borderOpacityPercent
                showTableGrid = existing.showTableGrid
                fontScale = existing.fontScale
                themeChoice = existing.themeChoice
                cornerStyle = existing.cornerStyle
                selectedProfileId = existing.profileId ?: profiles.firstOrNull()?.id
                selectedTopic = existing.quoteTopic
            }

            LichVietTheme(settings = appSettings) {
                MetroGlassBackground(modifier = Modifier.fillMaxSize()) {
                    Scaffold(containerColor = Color.Transparent) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "CẤU HÌNH WIDGET",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            val activeProfileLabel = profiles.firstOrNull { it.id == selectedProfileId }
                                ?.let { "${it.name} (${it.yearCanChi.fullVi})" }
                            WidgetLivePreviewCard(
                                kind = previewKind,
                                accentColor = Color(accentHex),
                                opacityPercent = opacityPercent,
                                cellOpacityPercent = cellOpacityPercent,
                                borderOpacityPercent = borderOpacityPercent,
                                showTableGrid = showTableGrid,
                                fontScale = fontScale,
                                themeChoice = themeChoice,
                                cornerStyle = cornerStyle,
                                isSystemDark = isSysDark,
                                profileLabel = activeProfileLabel,
                                quoteTopic = selectedTopic
                            )

                            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Màu nhấn Metro", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MetroPalette.allColors.forEach { option ->
                                            val hex = option.color.toArgb().toLong() and 0xFFFFFFFFL
                                            val selected = hex == accentHex
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(option.color)
                                                    .border(
                                                        width = if (selected) 3.dp else 1.dp,
                                                        color = if (selected) Color.White else Color.Transparent,
                                                        shape = SquareShape
                                                    )
                                                    .clickable { accentHex = hex }
                                            )
                                        }
                                    }
                                }
                            }

                            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Chủ đề widget (${WidgetThemeChoice.entries.size} theme)", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WidgetThemeChoice.entries.forEach { choice ->
                                            val selected = choice == themeChoice
                                            val chipBg = if (selected) Color(accentHex) else MaterialTheme.colorScheme.surfaceVariant
                                            val chipFg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                            Row(
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .background(chipBg, SquareShape)
                                                    .border(
                                                        width = if (selected) 2.dp else 1.dp,
                                                        color = if (selected) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                                                        shape = SquareShape
                                                    )
                                                    .clickable {
                                                        themeChoice = choice
                                                        choice.suggestedAccentHex?.let { accentHex = it }
                                                    }
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .background(Color(choice.previewSwatchHex), SquareShape)
                                                        .border(1.dp, Color.White.copy(alpha = 0.45f), SquareShape)
                                                )
                                                Text(choice.labelVi, color = chipFg, maxLines = 1)
                                            }
                                        }
                                    }

                                    Text("Kiểu bo góc widget", style = MaterialTheme.typography.titleMedium)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WidgetCornerStyle.entries.forEach { cs ->
                                            val selected = cs == cornerStyle
                                            val cShape = androidx.compose.foundation.shape.RoundedCornerShape(cs.radiusDp.dp)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .background(
                                                        if (selected) Color(accentHex) else MaterialTheme.colorScheme.surfaceVariant,
                                                        cShape
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (selected) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                                                        cShape
                                                    )
                                                    .clickable { cornerStyle = cs },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    cs.labelVi,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Hiển thị ô bảng mờ (Table cell)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = showTableGrid,
                                            onCheckedChange = { showTableGrid = it }
                                        )
                                    }

                                    Text(
                                        "Độ đục nền widget: $opacityPercent% (Trong suốt ${100 - opacityPercent}%)",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Slider(
                                        value = opacityPercent.toFloat(),
                                        onValueChange = { opacityPercent = it.toInt() },
                                        valueRange = 5f..100f
                                    )

                                    Text(
                                        "Độ rõ ô bảng mờ (Table cell): $cellOpacityPercent%",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Slider(
                                        value = cellOpacityPercent.toFloat(),
                                        onValueChange = { cellOpacityPercent = it.toInt() },
                                        valueRange = 0f..100f
                                    )

                                    Text(
                                        "Độ đậm viền ngoài widget: $borderOpacityPercent%",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Slider(
                                        value = borderOpacityPercent.toFloat(),
                                        onValueChange = { borderOpacityPercent = it.toInt() },
                                        valueRange = 0f..100f
                                    )

                                    Text("Cỡ chữ: ${"%.0f".format(fontScale * 100)}%", style = MaterialTheme.typography.bodyMedium)
                                    Slider(
                                        value = fontScale,
                                        onValueChange = { fontScale = it },
                                        valueRange = 0.85f..1.30f
                                    )
                                }
                            }

                            if (profiles.isNotEmpty()) {
                                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Hồ sơ tuổi hiển thị", style = MaterialTheme.typography.titleMedium)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            profiles.forEach { p ->
                                                val selected = p.id == selectedProfileId
                                                Box(
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .background(
                                                            if (selected) Color(accentHex) else MaterialTheme.colorScheme.surfaceVariant
                                                        )
                                                        .clickable { selectedProfileId = p.id }
                                                        .padding(horizontal = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "${p.name} (${p.yearCanChi.fullVi})",
                                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Chủ đề trâm ngôn (nếu dùng widget quote)", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        (listOf("") + quoteRepository.getAllTopics()).forEach { topic ->
                                            val label = topic.ifBlank { "Tất cả chủ đề" }
                                            val selected = topic == selectedTopic
                                            Box(
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .background(
                                                        if (selected) Color(accentHex) else MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                                    .clickable { selectedTopic = topic }
                                                    .padding(horizontal = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    label,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        WidgetPrefsRepo.saveConfig(
                                            this@WidgetConfigureActivity,
                                            appWidgetId,
                                            PerWidgetConfig(
                                                accentHex = accentHex,
                                                bgOpacityPercent = opacityPercent,
                                                cellOpacityPercent = cellOpacityPercent,
                                                borderOpacityPercent = borderOpacityPercent,
                                                showTableGrid = showTableGrid,
                                                fontScale = fontScale,
                                                themeChoice = themeChoice,
                                                cornerStyle = cornerStyle,
                                                profileId = selectedProfileId,
                                                quoteTopic = selectedTopic
                                            )
                                        )
                                        LichVietWidgetUpdater.updateAllWidgets(this@WidgetConfigureActivity)
                                        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                        setResult(Activity.RESULT_OK, resultValue)
                                        finish()
                                    }
                                },
                                shape = SquareShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(accentHex)),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text("LƯU & ÁP DỤNG WIDGET", color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
