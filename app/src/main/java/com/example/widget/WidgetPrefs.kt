package com.example.widget

import android.content.Context
import android.content.Intent
import android.os.Build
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
import androidx.glance.appwidget.cornerRadius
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
enum class WidgetThemeChoice(
    val labelVi: String,
    val previewSwatchHex: Long,
    val suggestedAccentHex: Long? = null
) {
    AUTO("Tự động", 0xFF334155),
    DARK("Kính đêm", 0xFF0A1424),
    LIGHT("Kính sáng", 0xFFF8FAFC),
    AMOLED("AMOLED", 0xFF000000),
    PAPER("Giấy dó", 0xFFFBF5E6, 0xFFB45309),
    TET_RED("Tết đỏ", 0xFF2B0710, 0xFFA20025),
    JADE_DARK("Ngọc bích", 0xFF06211A, 0xFF10B981),
    OCEAN_NIGHT("Biển đêm", 0xFF061A30, 0xFF38BDF8)
}

data class ResolvedWidgetThemeColors(
    val bgBase: Color,
    val borderColor: Color,
    val mainText: Color,
    val subText: Color,
    val isDark: Boolean
)

fun resolveWidgetThemeColors(
    choice: WidgetThemeChoice,
    isSystemDark: Boolean
): ResolvedWidgetThemeColors = when (choice) {
    WidgetThemeChoice.AUTO -> if (isSystemDark) {
        ResolvedWidgetThemeColors(
            bgBase = Color(0xFF0A1424),
            borderColor = Color.White.copy(alpha = 0.38f),
            mainText = Color(0xFFF8FAFC),
            subText = Color(0xFFCBD5E1),
            isDark = true
        )
    } else {
        ResolvedWidgetThemeColors(
            bgBase = Color(0xFFF8FAFC),
            borderColor = Color(0xFF0F172A).copy(alpha = 0.28f),
            mainText = Color(0xFF0F172A),
            subText = Color(0xFF334155),
            isDark = false
        )
    }
    WidgetThemeChoice.DARK -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFF0A1424),
        borderColor = Color.White.copy(alpha = 0.38f),
        mainText = Color(0xFFF8FAFC),
        subText = Color(0xFFCBD5E1),
        isDark = true
    )
    WidgetThemeChoice.LIGHT -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFFF8FAFC),
        borderColor = Color(0xFF0F172A).copy(alpha = 0.28f),
        mainText = Color(0xFF0F172A),
        subText = Color(0xFF334155),
        isDark = false
    )
    WidgetThemeChoice.AMOLED -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFF000000),
        borderColor = Color.White.copy(alpha = 0.42f),
        mainText = Color(0xFFF8FAFC),
        subText = Color(0xFFCBD5E1),
        isDark = true
    )
    WidgetThemeChoice.PAPER -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFFFBF5E6),
        borderColor = Color(0xFF78350F).copy(alpha = 0.28f),
        mainText = Color(0xFF292524),
        subText = Color(0xFF57534E),
        isDark = false
    )
    WidgetThemeChoice.TET_RED -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFF2B0710),
        borderColor = Color(0xFFF5B301).copy(alpha = 0.42f),
        mainText = Color(0xFFFFFBEB),
        subText = Color(0xFFFDE68A).copy(alpha = 0.80f),
        isDark = true
    )
    WidgetThemeChoice.JADE_DARK -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFF06211A),
        borderColor = Color(0xFF34D399).copy(alpha = 0.36f),
        mainText = Color(0xFFECFDF5),
        subText = Color(0xFFA7F3D0).copy(alpha = 0.80f),
        isDark = true
    )
    WidgetThemeChoice.OCEAN_NIGHT -> ResolvedWidgetThemeColors(
        bgBase = Color(0xFF061A30),
        borderColor = Color(0xFF38BDF8).copy(alpha = 0.36f),
        mainText = Color(0xFFF0F9FF),
        subText = Color(0xFFBAE6FD).copy(alpha = 0.80f),
        isDark = true
    )
}

@Serializable
enum class WidgetCornerStyle(
    val labelVi: String,
    val radiusDp: Int
) {
    SQUARE("Vuông", 0),
    SUBTLE("Bo nhẹ", 8),
    ROUNDED("Bo tròn", 20)
}

@Serializable
data class PerWidgetConfig(
    val accentHex: Long = 0xFF00ABA9,
    val bgOpacityPercent: Int = 78,
    val cellOpacityPercent: Int = 26,
    val borderOpacityPercent: Int = 0,
    val showTableGrid: Boolean = true,
    val fontScale: Float = 1.0f,
    val themeChoice: WidgetThemeChoice = WidgetThemeChoice.DARK,
    val cornerStyle: WidgetCornerStyle = WidgetCornerStyle.SQUARE,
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
    private const val META_PREFS = "lich_viet_widget_meta"
    private const val KEY_LAST_EPOCH_DAY = "last_updated_epoch_day"

    suspend fun updateAllWidgets(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        val widgets = listOf(
            DayWidget(),
            DayQuoteWidget(),
            MonthGridWidget(),
            MonthCompactWidget(),
            MonthQuoteCompactWidget(),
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
        context.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_EPOCH_DAY, LocalDate.now().toEpochDay())
            .apply()
    }

    suspend fun updateIfDateChanged(context: Context): Boolean {
        val prefs = context.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)
        val lastDay = prefs.getLong(KEY_LAST_EPOCH_DAY, Long.MIN_VALUE)
        val today = LocalDate.now().toEpochDay()
        return if (lastDay != today) {
            updateAllWidgets(context)
            true
        } else {
            false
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
    val colors = resolveWidgetThemeColors(config.themeChoice, isSystemDark)
    val alpha = (config.bgOpacityPercent / 100f).coerceIn(0.05f, 1.0f)
    val bgColor = colors.bgBase.copy(alpha = alpha)
    val borderFactor = (config.borderOpacityPercent / 100f).coerceIn(0f, 1f)
    val effectiveBorder = colors.borderColor.copy(alpha = (colors.borderColor.alpha * borderFactor * 1.6f).coerceIn(0f, 0.9f))
    val hasBorder = config.borderOpacityPercent > 0
    val radius = config.cornerStyle.radiusDp.dp

    val baseModifier = modifier
        .fillMaxSize()
        .let { m ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                m.cornerRadius(radius)
            } else m
        }
        .let { m ->
            if (hasBorder) m.background(ColorProvider(effectiveBorder)).padding(1.dp) else m
        }
        .let { if (onClick != null) it.clickable(onClick) else it }

    Box(modifier = baseModifier) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .let { m ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        m.cornerRadius((config.cornerStyle.radiusDp - 1).coerceAtLeast(0).dp)
                    } else m
                }
                .background(ColorProvider(bgColor))
                .padding(10.dp),
            content = content
        )
    }
}

fun widgetTextColor(config: PerWidgetConfig, isSystemDark: Boolean): Color =
    resolveWidgetThemeColors(config.themeChoice, isSystemDark).mainText

fun widgetSubTextColor(config: PerWidgetConfig, isSystemDark: Boolean): Color =
    resolveWidgetThemeColors(config.themeChoice, isSystemDark).subText

fun widgetCellFillColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    if (!config.showTableGrid) return Color.Transparent
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val maxAlpha = if (isDark) 0.34f else 0.22f
    val tint = if (isDark) Color.White else Color(0xFF0F172A)
    return tint.copy(alpha = (factor * maxAlpha).coerceIn(0f, 0.40f))
}

fun widgetEmptyCellColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    if (!config.showTableGrid) return Color.Transparent
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val tint = if (isDark) Color.White else Color(0xFF0F172A)
    return tint.copy(alpha = (factor * if (isDark) 0.14f else 0.09f).coerceIn(0f, 0.18f))
}

fun widgetGoodCellColor(goodColor: Color, config: PerWidgetConfig, isSystemDark: Boolean): Color {
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val alpha = (0.14f + factor * if (isDark) 0.34f else 0.26f).coerceIn(0.10f, 0.56f)
    return goodColor.copy(alpha = alpha)
}

fun widgetBadCellColor(badColor: Color, config: PerWidgetConfig, isSystemDark: Boolean): Color {
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val alpha = (0.12f + factor * if (isDark) 0.30f else 0.22f).coerceIn(0.08f, 0.50f)
    return badColor.copy(alpha = alpha)
}

fun widgetHeaderCellColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    if (!config.showTableGrid) return Color.Transparent
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val tint = if (isDark) Color.White else Color(0xFF0F172A)
    return tint.copy(alpha = (factor * if (isDark) 0.22f else 0.14f).coerceIn(0f, 0.28f))
}

fun widgetCellBorderColor(config: PerWidgetConfig, isSystemDark: Boolean): Color {
    if (!config.showTableGrid) return Color.Transparent
    val isDark = resolveWidgetThemeColors(config.themeChoice, isSystemDark).isDark
    val factor = (config.cellOpacityPercent / 100f).coerceIn(0f, 1f)
    val tint = if (isDark) Color.White else Color(0xFF0F172A)
    return tint.copy(alpha = (factor * if (isDark) 0.28f else 0.18f).coerceIn(0f, 0.32f))
}
