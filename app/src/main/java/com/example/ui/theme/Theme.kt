package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.local.prefs.ThemeAndAppSettings
import com.example.data.local.prefs.ThemeMode

@Immutable
data class AppThemeConfig(
    val settings: ThemeAndAppSettings = ThemeAndAppSettings(),
    val isDark: Boolean = true,
    val isAmoled: Boolean = false,
    val accent: Color = MetroPalette.Teal,
    val secondaryAccent: Color = MetroPalette.Cobalt,
    val glassBlurFraction: Float = 0.65f,
    val glassOpacityFraction: Float = 0.22f,
    val bgTop: Color = Color(0xFF060B16),
    val bgBottom: Color = Color(0xFF0D1E38),
    val goodDayColor: Color = MetroPalette.DefaultGoodDay,
    val badDayColor: Color = MetroPalette.DefaultBadDay,
    val weekendColor: Color = MetroPalette.DefaultWeekend,
    val holidayColor: Color = MetroPalette.DefaultHoliday,
    val todayColor: Color = MetroPalette.DefaultToday,
    val lunarTextColor: Color = MetroPalette.DefaultLunarText
)

val LocalAppThemeConfig = staticCompositionLocalOf { AppThemeConfig() }

@Composable
fun LichVietTheme(
    settings: ThemeAndAppSettings = ThemeAndAppSettings(),
    seasonalTint: Pair<Color, Color>? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isAmoled = settings.themeMode == ThemeMode.AMOLED
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val rawAccent = Color(settings.accentColorHex)
    val rawSecondaryAccent = Color(settings.secondaryAccentHex)

    val (baseTop, baseBottom) = when {
        isAmoled -> Color(0xFF000000) to Color(0xFF05070B)
        settings.useSeasonalBackground && seasonalTint != null && isDark ->
            seasonalTint.first to seasonalTint.second
        isDark && settings.presetId.themeMode != ThemeMode.LIGHT ->
            Color(settings.presetId.bgTopHex) to Color(settings.presetId.bgBottomHex)
        isDark -> Color(0xFF060B16) to Color(0xFF0D1E38)
        !isDark && settings.presetId.themeMode == ThemeMode.LIGHT ->
            Color(settings.presetId.bgTopHex) to Color(settings.presetId.bgBottomHex)
        else -> Color(0xFFF3F6FA) to Color(0xFFE1E8F2)
    }

    val context = LocalContext.current
    val colorScheme = when {
        settings.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                base.copy(background = Color.Black, surface = Color(0xFF080A0E))
            } else base
        }
        isDark -> darkColorScheme(
            primary = rawAccent,
            onPrimary = rawAccent.contrastTextColor(),
            secondary = rawSecondaryAccent,
            onSecondary = rawSecondaryAccent.contrastTextColor(),
            tertiary = Color(settings.holidayColorHex),
            background = if (isAmoled) Color.Black else baseTop,
            onBackground = Color(0xFFF8FAFC),
            surface = if (isAmoled) Color(0xFF07090D) else Color(0xFF0F172A),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF475569),
            error = Color(settings.badDayColorHex),
            onError = Color.White
        )
        else -> lightColorScheme(
            primary = rawAccent.readableOnSurface(isDark = false),
            onPrimary = rawAccent.readableOnSurface(isDark = false).contrastTextColor(),
            secondary = rawSecondaryAccent.readableOnSurface(isDark = false),
            onSecondary = rawSecondaryAccent.readableOnSurface(isDark = false).contrastTextColor(),
            tertiary = Color(settings.holidayColorHex).readableOnSurface(isDark = false),
            background = baseTop,
            onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = Color(0xFF334155),
            outline = Color(0xFF94A3B8),
            error = Color(settings.badDayColorHex).readableOnSurface(isDark = false),
            onError = Color.White
        )
    }

    val effectiveAccent = if (settings.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        colorScheme.primary
    } else {
        rawAccent
    }
    val effectiveSecondary = if (settings.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        colorScheme.secondary
    } else {
        rawSecondaryAccent
    }

    val effectiveScale = if (settings.simpleMode) maxOf(settings.fontScale, 1.18f) else settings.fontScale
    val typography = buildAppTypography(effectiveScale)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val config = AppThemeConfig(
        settings = settings,
        isDark = isDark,
        isAmoled = isAmoled,
        accent = effectiveAccent,
        secondaryAccent = effectiveSecondary,
        glassBlurFraction = (settings.glassBlurPercent / 100f).coerceIn(0f, 1f),
        glassOpacityFraction = (settings.glassOpacityPercent / 100f).coerceIn(0.05f, 0.95f),
        bgTop = baseTop,
        bgBottom = baseBottom,
        goodDayColor = Color(settings.goodDayColorHex).readableOnSurface(isDark),
        badDayColor = Color(settings.badDayColorHex).readableOnSurface(isDark),
        weekendColor = Color(settings.weekendColorHex).readableOnSurface(isDark),
        holidayColor = Color(settings.holidayColorHex).readableOnSurface(isDark),
        todayColor = Color(settings.todayColorHex).readableOnSurface(isDark),
        lunarTextColor = if (isDark) Color(settings.lunarTextColorHex) else Color(0xFF475569)
    )

    CompositionLocalProvider(
        LocalAppThemeConfig provides config,
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
