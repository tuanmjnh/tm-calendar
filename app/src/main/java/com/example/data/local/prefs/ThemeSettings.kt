package com.example.data.local.prefs

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode(val labelVi: String) {
    SYSTEM("Tự động"),
    LIGHT("Sáng"),
    DARK("Tối"),
    AMOLED("AMOLED Đen")
}

@Serializable
enum class ThemePresetId(
    val displayNameVi: String,
    val descriptionVi: String,
    val themeMode: ThemeMode,
    val accentHex: Long,
    val secondaryAccentHex: Long,
    val glassBlurPercent: Int,
    val glassOpacityPercent: Int,
    val bgTopHex: Long,
    val bgBottomHex: Long
) {
    GLASS_NIGHT(
        displayNameVi = "Glass Night",
        descriptionVi = "Nền tối kính mờ, nhấn Cyan & Cobalt",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFF00ABA9,
        secondaryAccentHex = 0xFF0050EF,
        glassBlurPercent = 65,
        glassOpacityPercent = 22,
        bgTopHex = 0xFF060B16,
        bgBottomHex = 0xFF0D1E38
    ),
    METRO_CLASSIC(
        displayNameVi = "Metro Classic",
        descriptionVi = "Ô màu phẳng sắc nét, tương phản cao",
        themeMode = ThemeMode.SYSTEM,
        accentHex = 0xFF1BA1E2,
        secondaryAccentHex = 0xFF60A917,
        glassBlurPercent = 0,
        glassOpacityPercent = 85,
        bgTopHex = 0xFF0F172A,
        bgBottomHex = 0xFF1E293B
    ),
    TET_DO(
        displayNameVi = "Tết Đỏ",
        descriptionVi = "Đỏ son truyền thống và vàng đồng rực rỡ",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFFA20025,
        secondaryAccentHex = 0xFFF0A30A,
        glassBlurPercent = 50,
        glassOpacityPercent = 26,
        bgTopHex = 0xFF21060B,
        bgBottomHex = 0xFF470B15
    ),
    TRA_XANH(
        displayNameVi = "Trà Xanh",
        descriptionVi = "Xanh ngọc dịu mắt, thanh nhã đọc lịch",
        themeMode = ThemeMode.LIGHT,
        accentHex = 0xFF008A00,
        secondaryAccentHex = 0xFF6D8764,
        glassBlurPercent = 45,
        glassOpacityPercent = 42,
        bgTopHex = 0xFFEBF5EE,
        bgBottomHex = 0xFFD2E7D8
    ),
    MUC_TAU(
        displayNameVi = "Mực Tàu",
        descriptionVi = "Đen AMOLED sâu thẳm, chữ sắc nét",
        themeMode = ThemeMode.AMOLED,
        accentHex = 0xFFF0A30A,
        secondaryAccentHex = 0xFF647687,
        glassBlurPercent = 30,
        glassOpacityPercent = 16,
        bgTopHex = 0xFF000000,
        bgBottomHex = 0xFF080A0F
    ),
    HOANG_HON(
        displayNameVi = "Hoàng Hôn",
        descriptionVi = "Cam hổ phách ấm áp giao thoa tím chàm",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFFFA6800,
        secondaryAccentHex = 0xFFAA00FF,
        glassBlurPercent = 60,
        glassOpacityPercent = 24,
        bgTopHex = 0xFF1F0C1F,
        bgBottomHex = 0xFF3A1812
    )
}

@Serializable
enum class QuoteDisplayMode(val labelVi: String) {
    FIXED_DAILY("Theo ngày cố định"),
    RANDOM("Ngẫu nhiên")
}

@Serializable
data class ScoringWeightsConfig(
    val trucWeight: Int = 25,
    val tuWeight: Int = 20,
    val hoangDaoWeight: Int = 20,
    val starsWeight: Int = 20,
    val tabooPenaltyWeight: Int = 15
)

@Serializable
data class ThemeAndAppSettings(
    val presetId: ThemePresetId = ThemePresetId.GLASS_NIGHT,
    val themeMode: ThemeMode = ThemePresetId.GLASS_NIGHT.themeMode,
    val useDynamicColor: Boolean = false,
    val accentColorHex: Long = ThemePresetId.GLASS_NIGHT.accentHex,
    val secondaryAccentHex: Long = ThemePresetId.GLASS_NIGHT.secondaryAccentHex,
    val glassBlurPercent: Int = ThemePresetId.GLASS_NIGHT.glassBlurPercent,
    val glassOpacityPercent: Int = ThemePresetId.GLASS_NIGHT.glassOpacityPercent,
    val customBackgroundUri: String? = null,
    val useSeasonalBackground: Boolean = true,
    // Màu tuỳ chỉnh riêng cho từng loại ngày
    val goodDayColorHex: Long = 0xFF10B981,
    val badDayColorHex: Long = 0xFFEF4444,
    val weekendColorHex: Long = 0xFF38BDF8,
    val holidayColorHex: Long = 0xFFF59E0B,
    val todayColorHex: Long = 0xFF00ABA9,
    val lunarTextColorHex: Long = 0xFF94A3B8,
    // Trợ năng & hiển thị
    val fontScale: Float = 1.0f,
    val showHanNom: Boolean = true,
    val simpleMode: Boolean = false,
    val reduceMotion: Boolean = false,
    // Trâm ngôn & thông báo
    val quoteDisplayMode: QuoteDisplayMode = QuoteDisplayMode.FIXED_DAILY,
    val favoriteQuoteTopics: Set<String> = emptySet(),
    val morningNotificationEnabled: Boolean = true,
    val morningNotificationHour: Int = 6,
    val morningNotificationMinute: Int = 30,
    val lunarFirstAndFullMoonReminder: Boolean = true,
    // Trọng số chấm điểm & trạng thái onboarding
    val scoringWeights: ScoringWeightsConfig = ScoringWeightsConfig(),
    val activeProfileId: Long? = null,
    val onboardingCompleted: Boolean = false
)
