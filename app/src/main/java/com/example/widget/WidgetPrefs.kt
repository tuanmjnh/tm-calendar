package com.example.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.core.calendar.CalendarCache
import com.example.core.scoring.CompatibilityEngine
import com.example.core.scoring.DayScoringEngine
import com.example.data.local.prefs.SettingsDataStore
import com.example.data.repository.EventRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.QuoteRepository
import com.example.worker.NotificationHelper
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.widgetPrefsStore: DataStore<Preferences> by preferencesDataStore(
    name = "lich_viet_widget_prefs"
)

@Serializable
enum class WidgetThemeChoice(val labelVi: String) {
    AUTO("Tự động"),
    DARK("Tối"),
    LIGHT("Sáng")
}

@Serializable
data class PerWidgetConfig(
    val accentHex: Long = 0xFF00ABA9,
    val bgOpacityPercent: Int = 78,
    val fontScale: Float = 1.0f,
    val themeChoice: WidgetThemeChoice = WidgetThemeChoice.DARK,
    val profileId: Long? = null,
    val quoteTopic: String = ""
)

object WidgetPrefsRepo {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun getConfig(context: Context, appWidgetId: Int): PerWidgetConfig {
        val key = stringPreferencesKey("widget_$appWidgetId")
        val raw = context.widgetPrefsStore.data.first()[key] ?: return PerWidgetConfig()
        return runCatching { json.decodeFromString<PerWidgetConfig>(raw) }
            .getOrDefault(PerWidgetConfig())
    }

    suspend fun saveConfig(context: Context, appWidgetId: Int, config: PerWidgetConfig) {
        val key = stringPreferencesKey("widget_$appWidgetId")
        context.widgetPrefsStore.edit { prefs ->
            prefs[key] = json.encodeToString(config)
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun calendarCache(): CalendarCache
    fun dayScoringEngine(): DayScoringEngine
    fun compatibilityEngine(): CompatibilityEngine
    fun profileRepository(): ProfileRepository
    fun eventRepository(): EventRepository
    fun quoteRepository(): QuoteRepository
    fun settingsDataStore(): SettingsDataStore
}

object LichVietWidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        val widgets = listOf(
            DayWidget(),
            DayQuoteWidget(),
            MonthGridWidget(),
            PersonalScoreWidget(),
            ZodiacHoursWidget(),
            UpcomingEventsWidget()
        )
        widgets.forEach { widget ->
            runCatching {
                val ids = manager.getGlanceIds(widget::class.java)
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

fun openDateAction(context: Context, date: LocalDate): Action {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(NotificationHelper.EXTRA_TARGET_EPOCH_DAY, date.toEpochDay())
    }
    return actionStartActivity(intent)
}

@androidx.compose.runtime.Composable
fun GlanceGlassFrame(
    config: PerWidgetConfig,
    isSystemDark: Boolean,
    modifier: GlanceModifier = GlanceModifier,
    onClick: Action? = null,
    content: @androidx.compose.runtime.Composable () -> Unit
) {
    val useDark = when (config.themeChoice) {
        WidgetThemeChoice.DARK -> true
        WidgetThemeChoice.LIGHT -> false
        WidgetThemeChoice.AUTO -> isSystemDark
    }
    val alpha = (config.bgOpacityPercent / 100f).coerceIn(0.15f, 0.96f)
    val bgColor = if (useDark) Color(0xFF0A1424).copy(alpha = alpha) else Color(0xFFF8FAFC).copy(alpha = alpha)
    val borderColor = if (useDark) Color.White.copy(alpha = 0.24f) else Color(0xFF0F172A).copy(alpha = 0.20f)

    // Viền mảnh 1.dp giả lập khung kính góc vuông tuyệt đối 0dp, không phụ thuộc blur launcher
    val baseModifier = modifier
        .fillMaxSize()
        .background(ColorProvider(borderColor))
        .padding(1.dp)
        .let { if (onClick != null) it.clickable(onClick) else it }

    Box(modifier = baseModifier) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(bgColor))
                .padding(10.dp),
            content = content
        )
    }
}

fun widgetTextColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    val useDark = when (config.themeChoice) {
        WidgetThemeChoice.DARK -> true
        WidgetThemeChoice.LIGHT -> false
        WidgetThemeChoice.AUTO -> isSystemDark
    }
    return if (useDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
}

fun widgetSubTextColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    val useDark = when (config.themeChoice) {
        WidgetThemeChoice.DARK -> true
        WidgetThemeChoice.LIGHT -> false
        WidgetThemeChoice.AUTO -> isSystemDark
    }
    return if (useDark) Color(0xFF94A3B8) else Color(0xFF475569)
}
