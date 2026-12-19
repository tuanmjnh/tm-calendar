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
    ),
    GIAY_DO(
        displayNameVi = "Giấy Dó",
        descriptionVi = "Kem giấy cổ dịu mắt, nhấn nâu đất ấm",
        themeMode = ThemeMode.LIGHT,
        accentHex = 0xFFB45309,
        secondaryAccentHex = 0xFF78350F,
        glassBlurPercent = 25,
        glassOpacityPercent = 58,
        bgTopHex = 0xFFFBF6EC,
        bgBottomHex = 0xFFEFE3CA
    ),
    HOA_DAO(
        displayNameVi = "Hoa Đào",
        descriptionVi = "Hồng phấn mùa xuân nhẹ nhàng, tươi sáng",
        themeMode = ThemeMode.LIGHT,
        accentHex = 0xFFDB2777,
        secondaryAccentHex = 0xFFBE123C,
        glassBlurPercent = 40,
        glassOpacityPercent = 48,
        bgTopHex = 0xFFFFF1F5,
        bgBottomHex = 0xFFFCE7F3
    ),
    NGOC_BICH(
        displayNameVi = "Ngọc Bích",
        descriptionVi = "Xanh rừng sâu huyền bí, nhấn lục bảo sáng",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFF10B981,
        secondaryAccentHex = 0xFF14B8A6,
        glassBlurPercent = 65,
        glassOpacityPercent = 24,
        bgTopHex = 0xFF051914,
        bgBottomHex = 0xFF0D3428
    ),
    BIEN_SAU(
        displayNameVi = "Biển Sâu",
        descriptionVi = "Xanh hải quân mát lành, điểm xanh băng",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFF38BDF8,
        secondaryAccentHex = 0xFF2563EB,
        glassBlurPercent = 68,
        glassOpacityPercent = 22,
        bgTopHex = 0xFF041326,
        bgBottomHex = 0xFF0C3357
    ),
    THUY_MAC(
        displayNameVi = "Thủy Mặc",
        descriptionVi = "Xám mực tối giản, tinh gọn kiểu báo giấy",
        themeMode = ThemeMode.LIGHT,
        accentHex = 0xFF18181B,
        secondaryAccentHex = 0xFF52525B,
        glassBlurPercent = 15,
        glassOpacityPercent = 68,
        bgTopHex = 0xFFF4F4F5,
        bgBottomHex = 0xFFE4E4E7
    ),
    CUC_QUANG(
        displayNameVi = "Cực Quang",
        descriptionVi = "Tím đêm sâu thẳm pha ánh tím & bạc hà",
        themeMode = ThemeMode.DARK,
        accentHex = 0xFFA855F7,
        secondaryAccentHex = 0xFF2DD4BF,
        glassBlurPercent = 70,
        glassOpacityPercent = 22,
        bgTopHex = 0xFF0B0820,
        bgBottomHex = 0xFF1E1042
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
enum class PageTransitionStyle(val labelVi: String) {
    NONE("Không"),
    FADE("Mờ dần"),
    SLIDE("Trượt nhẹ"),
    FADE_SCALE("Mờ & Phóng")
}

@Serializable
enum class AppUiStyle(
    val labelVi: String,
    val descriptionVi: String,
    val defaultRadius: CornerRadiusStyle,
    val defaultCardRadiusDp: Int,
    val defaultControlRadiusDp: Int,
    val defaultBorderWidthDp: Float,
    val defaultBorderOpacityPercent: Int,
    val defaultGlassOpacityPercent: Int,
    val defaultHighlightPercent: Int
) {
    LINEAR_GLASS(
        labelVi = "Linear Glass",
        descriptionVi = "Kính phẳng sắc nét, viền mảnh tương phản cao",
        defaultRadius = CornerRadiusStyle.SOFT,
        defaultCardRadiusDp = 14,
        defaultControlRadiusDp = 10,
        defaultBorderWidthDp = 1.0f,
        defaultBorderOpacityPercent = 24,
        defaultGlassOpacityPercent = 66,
        defaultHighlightPercent = 50
    ),
    BENTO_UI(
        labelVi = "Bento UI",
        descriptionVi = "Khối hộp gọn gàng, bo đều hiện đại",
        defaultRadius = CornerRadiusStyle.SQUARE,
        defaultCardRadiusDp = 0,
        defaultControlRadiusDp = 0,
        defaultBorderWidthDp = 1.0f,
        defaultBorderOpacityPercent = 18,
        defaultGlassOpacityPercent = 78,
        defaultHighlightPercent = 30
    ),
    METRO_FLAT(
        labelVi = "Metro Phẳng",
        descriptionVi = "Ô màu phẳng vuông vức, tương phản mạnh",
        defaultRadius = CornerRadiusStyle.SQUARE,
        defaultCardRadiusDp = 0,
        defaultControlRadiusDp = 0,
        defaultBorderWidthDp = 1.0f,
        defaultBorderOpacityPercent = 30,
        defaultGlassOpacityPercent = 72,
        defaultHighlightPercent = 18
    ),
    MATERIAL_TONAL(
        labelVi = "Material Dịu",
        descriptionVi = "Bề mặt mịn bo tròn sâu, thân thiện",
        defaultRadius = CornerRadiusStyle.ROUNDED,
        defaultCardRadiusDp = 24,
        defaultControlRadiusDp = 18,
        defaultBorderWidthDp = 0.75f,
        defaultBorderOpacityPercent = 12,
        defaultGlassOpacityPercent = 92,
        defaultHighlightPercent = 10
    ),
    EDITORIAL_PAPER(
        labelVi = "Tạp Chí",
        descriptionVi = "Nền mờ thanh lịch kèm viền nhấn trên",
        defaultRadius = CornerRadiusStyle.SUBTLE,
        defaultCardRadiusDp = 6,
        defaultControlRadiusDp = 4,
        defaultBorderWidthDp = 1.25f,
        defaultBorderOpacityPercent = 32,
        defaultGlassOpacityPercent = 90,
        defaultHighlightPercent = 12
    )
}

@Serializable
enum class CornerRadiusStyle(
    val labelVi: String,
    val cardRadiusDp: Int,
    val controlRadiusDp: Int,
    val pillPercent: Int
) {
    SQUARE("Vuông", 0, 0, 0),
    SUBTLE("Bo nhẹ", 8, 6, 18),
    SOFT("Bo vừa", 16, 12, 50),
    ROUNDED("Bo tròn", 24, 18, 50)
}

@Serializable
data class ThemeAndAppSettings(
    val presetId: ThemePresetId = ThemePresetId.GLASS_NIGHT,
    val uiStyle: AppUiStyle = AppUiStyle.BENTO_UI,
    val cornerRadiusStyle: CornerRadiusStyle = CornerRadiusStyle.SQUARE,
    val cardCornerRadiusDp: Int = 0,
    val controlCornerRadiusDp: Int = 0,
    val borderWidthDp: Float = 1.0f,
    val borderOpacityPercent: Int = 18,
    val glassHighlightPercent: Int = 30,
    val pageTransitionStyle: PageTransitionStyle = PageTransitionStyle.FADE,
    val transitionDurationMs: Int = 190,
    val themeMode: ThemeMode = ThemePresetId.GLASS_NIGHT.themeMode,
    val useDynamicColor: Boolean = false,
    val accentColorHex: Long = ThemePresetId.GLASS_NIGHT.accentHex,
    val secondaryAccentHex: Long = ThemePresetId.GLASS_NIGHT.secondaryAccentHex,
    val glassBlurPercent: Int = ThemePresetId.GLASS_NIGHT.glassBlurPercent,
    val glassOpacityPercent: Int = 78,
    val customBackgroundUri: String? = "builtin:linear_obsidian",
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
