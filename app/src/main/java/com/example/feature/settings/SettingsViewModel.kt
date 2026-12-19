package com.example.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.prefs.AppUiStyle
import com.example.data.local.prefs.CornerRadiusStyle
import com.example.data.local.prefs.PageTransitionStyle
import com.example.data.local.prefs.ScoringWeightsConfig
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.data.local.prefs.ThemeMode
import com.example.data.local.prefs.ThemePresetId
import com.example.data.repository.BackupRepository
import com.example.worker.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val backupRepository: BackupRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    val settingsState: StateFlow<ThemeAndAppSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeAndAppSettings()
        )

    private val _backupStatus = MutableStateFlow<String?>(null)
    val backupStatus: StateFlow<String?> = _backupStatus

    fun applyPreset(preset: ThemePresetId) {
        viewModelScope.launch { settingsDataStore.applyPreset(preset) }
    }

    fun setUiStyle(style: AppUiStyle) {
        viewModelScope.launch {
            settingsDataStore.update {
                it.copy(
                    uiStyle = style,
                    cornerRadiusStyle = style.defaultRadius,
                    cardCornerRadiusDp = style.defaultCardRadiusDp,
                    controlCornerRadiusDp = style.defaultControlRadiusDp,
                    borderWidthDp = style.defaultBorderWidthDp,
                    borderOpacityPercent = style.defaultBorderOpacityPercent,
                    glassOpacityPercent = style.defaultGlassOpacityPercent,
                    glassHighlightPercent = style.defaultHighlightPercent
                )
            }
        }
    }

    fun setCornerRadiusStyle(radius: CornerRadiusStyle) {
        viewModelScope.launch {
            settingsDataStore.update {
                it.copy(
                    cornerRadiusStyle = radius,
                    cardCornerRadiusDp = radius.cardRadiusDp,
                    controlCornerRadiusDp = radius.controlRadiusDp
                )
            }
        }
    }

    fun setCardCornerRadius(dp: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(cardCornerRadiusDp = dp.coerceIn(0, 28)) } }
    }

    fun setControlCornerRadius(dp: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(controlCornerRadiusDp = dp.coerceIn(0, 24)) } }
    }

    fun setBorderWidth(dp: Float) {
        viewModelScope.launch { settingsDataStore.update { it.copy(borderWidthDp = dp.coerceIn(0f, 2.5f)) } }
    }

    fun setBorderOpacity(percent: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(borderOpacityPercent = percent.coerceIn(0, 70)) } }
    }

    fun setGlassHighlight(percent: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(glassHighlightPercent = percent.coerceIn(0, 100)) } }
    }

    fun setPageTransitionStyle(style: PageTransitionStyle) {
        viewModelScope.launch { settingsDataStore.update { it.copy(pageTransitionStyle = style) } }
    }

    fun setTransitionDuration(ms: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(transitionDurationMs = ms.coerceIn(80, 360)) } }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsDataStore.update { it.copy(themeMode = mode) } }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.update { it.copy(useDynamicColor = enabled) } }
    }

    fun setAccentHex(hex: Long) {
        viewModelScope.launch { settingsDataStore.update { it.copy(accentColorHex = hex) } }
    }

    fun setGlassBlur(percent: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(glassBlurPercent = percent.coerceIn(0, 100)) } }
    }

    fun setGlassOpacity(percent: Int) {
        viewModelScope.launch { settingsDataStore.update { it.copy(glassOpacityPercent = percent.coerceIn(5, 95)) } }
    }

    fun setCustomBackgroundUri(uri: String?) {
        viewModelScope.launch { settingsDataStore.update { it.copy(customBackgroundUri = uri) } }
    }

    fun setSeasonalBackground(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.update { it.copy(useSeasonalBackground = enabled) } }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { settingsDataStore.update { it.copy(fontScale = scale.coerceIn(0.85f, 1.45f)) } }
    }

    fun setShowHanNom(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.update { it.copy(showHanNom = enabled) } }
    }

    fun setSimpleMode(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.update { it.copy(simpleMode = enabled) } }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.update { it.copy(reduceMotion = enabled) } }
    }

    fun updateDayColor(
        goodHex: Long? = null,
        badHex: Long? = null,
        weekendHex: Long? = null,
        holidayHex: Long? = null,
        todayHex: Long? = null
    ) {
        viewModelScope.launch {
            settingsDataStore.update {
                it.copy(
                    goodDayColorHex = goodHex ?: it.goodDayColorHex,
                    badDayColorHex = badHex ?: it.badDayColorHex,
                    weekendColorHex = weekendHex ?: it.weekendColorHex,
                    holidayColorHex = holidayHex ?: it.holidayColorHex,
                    todayColorHex = todayHex ?: it.todayColorHex
                )
            }
        }
    }

    fun updateScoringWeights(weights: ScoringWeightsConfig) {
        viewModelScope.launch { settingsDataStore.update { it.copy(scoringWeights = weights) } }
    }

    fun updateMorningSchedule(enabled: Boolean, hour: Int, minute: Int, mung1Ram: Boolean) {
        viewModelScope.launch {
            settingsDataStore.update {
                it.copy(
                    morningNotificationEnabled = enabled,
                    morningNotificationHour = hour.coerceIn(0, 23),
                    morningNotificationMinute = minute.coerceIn(0, 59),
                    lunarFirstAndFullMoonReminder = mung1Ram
                )
            }
            alarmScheduler.scheduleMorningNotification()
        }
    }

    suspend fun exportFullBackup(): String = backupRepository.exportBackupJson()

    fun importFullBackup(rawJson: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            val res = backupRepository.importBackupJson(rawJson, replaceExisting)
            _backupStatus.value = res.getOrElse { "Lỗi khôi phục: ${it.message}" }
            alarmScheduler.rescheduleAll()
            alarmScheduler.triggerImmediateWidgetUpdate()
        }
    }

    fun exportPresetJson(): String = settingsDataStore.exportSettingsJson(settingsState.value)

    fun importPresetJson(raw: String) {
        viewModelScope.launch {
            val ok = settingsDataStore.importSettingsJson(raw)
            _backupStatus.value = if (ok) "Đã nhập cấu hình giao diện thành công." else "JSON giao diện không hợp lệ."
        }
    }

    fun clearBackupStatus() {
        _backupStatus.value = null
    }
}
