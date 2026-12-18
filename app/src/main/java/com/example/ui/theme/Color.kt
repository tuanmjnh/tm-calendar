package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Bảng 20 màu nhấn chuẩn phong cách Metro (Windows Phone) và các bộ màu giao diện mặc định.
 */
data class MetroColorOption(
    val id: String,
    val nameVi: String,
    val color: Color
)

object MetroPalette {
    val Lime = Color(0xFFA4C400)
    val Green = Color(0xFF60A917)
    val Emerald = Color(0xFF008A00)
    val Teal = Color(0xFF00ABA9)
    val Cyan = Color(0xFF1BA1E2)
    val Cobalt = Color(0xFF0050EF)
    val Indigo = Color(0xFF6A00FF)
    val Violet = Color(0xFFAA00FF)
    val Pink = Color(0xFFF472D0)
    val Magenta = Color(0xFFD80073)
    val Crimson = Color(0xFFA20025)
    val Red = Color(0xFFE51400)
    val Orange = Color(0xFFFA6800)
    val Amber = Color(0xFFF0A30A)
    val Yellow = Color(0xFFE3C800)
    val Brown = Color(0xFF825A2C)
    val Olive = Color(0xFF6D8764)
    val Steel = Color(0xFF647687)
    val Mauve = Color(0xFF76608A)
    val Taupe = Color(0xFF87794E)

    val allColors: List<MetroColorOption> = listOf(
        MetroColorOption("lime", "Chanh", Lime),
        MetroColorOption("green", "Lá", Green),
        MetroColorOption("emerald", "Ngọc lục", Emerald),
        MetroColorOption("teal", "Ngọc lam", Teal),
        MetroColorOption("cyan", "Xanh lơ", Cyan),
        MetroColorOption("cobalt", "Coban", Cobalt),
        MetroColorOption("indigo", "Chàm", Indigo),
        MetroColorOption("violet", "Tím", Violet),
        MetroColorOption("pink", "Hồng", Pink),
        MetroColorOption("magenta", "Đỏ tía", Magenta),
        MetroColorOption("crimson", "Đỏ thẫm", Crimson),
        MetroColorOption("red", "Đỏ", Red),
        MetroColorOption("orange", "Cam", Orange),
        MetroColorOption("amber", "Hổ phách", Amber),
        MetroColorOption("yellow", "Vàng", Yellow),
        MetroColorOption("brown", "Nâu", Brown),
        MetroColorOption("olive", "Ô liu", Olive),
        MetroColorOption("steel", "Thép", Steel),
        MetroColorOption("mauve", "Hoa cà", Mauve),
        MetroColorOption("taupe", "Xám nâu", Taupe)
    )

    // Màu ngữ nghĩa mặc định cho lịch Việt
    val DefaultGoodDay = Color(0xFF10B981)
    val DefaultBadDay = Color(0xFFEF4444)
    val DefaultWeekend = Color(0xFF38BDF8)
    val DefaultHoliday = Color(0xFFF59E0B)
    val DefaultToday = Color(0xFF00ABA9)
    val DefaultLunarText = Color(0xFF94A3B8)
}

/**
 * Chọn màu chữ trắng hoặc đen sao cho đạt độ tương phản đọc tốt (WCAG AA) trên nền bất kỳ.
 */
fun Color.contrastTextColor(): Color {
    return if (luminance() > 0.42f) Color(0xFF0B111A) else Color(0xFFF8FAFC)
}

/**
 * Điều chỉnh độ đậm của màu ngữ nghĩa khi hiển thị chữ/viền trên nền sáng để luôn rõ nét.
 */
fun Color.readableOnSurface(isDark: Boolean): Color {
    if (isDark) return this
    return if (luminance() > 0.28f) lerp(this, Color(0xFF0F172A), 0.42f) else this
}
