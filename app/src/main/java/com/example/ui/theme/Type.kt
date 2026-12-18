package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Tách riêng font số lớn kiểu Metro (Inter) và font nội dung tiếng Việt sắc nét (Be Vietnam Pro).
 */
val MetroNumberFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Light),
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val VietnameseBodyFontFamily = FontFamily(
    Font(R.font.be_vietnam_pro, FontWeight.Normal),
    Font(R.font.be_vietnam_pro, FontWeight.Medium),
    Font(R.font.be_vietnam_pro, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro, FontWeight.Bold)
)

fun buildAppTypography(fontScale: Float = 1.0f): Typography {
    val s = fontScale.coerceIn(0.85f, 1.45f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = MetroNumberFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = (56 * s).sp,
            lineHeight = (62 * s).sp,
            letterSpacing = (-1.0).sp
        ),
        displayMedium = TextStyle(
            fontFamily = MetroNumberFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = (42 * s).sp,
            lineHeight = (48 * s).sp,
            letterSpacing = (-0.5).sp
        ),
        displaySmall = TextStyle(
            fontFamily = MetroNumberFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (32 * s).sp,
            lineHeight = (38 * s).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = (28 * s).sp,
            lineHeight = (34 * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22 * s).sp,
            lineHeight = (28 * s).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * s).sp,
            lineHeight = (24 * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (17 * s).sp,
            lineHeight = (23 * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (15 * s).sp,
            lineHeight = (21 * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * s).sp,
            lineHeight = (18 * s).sp,
            letterSpacing = 0.4.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * s).sp,
            lineHeight = (22 * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5 * s).sp,
            lineHeight = (19.5 * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * s).sp,
            lineHeight = (16 * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = MetroNumberFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13.5 * s).sp,
            lineHeight = (18 * s).sp,
            letterSpacing = 0.3.sp
        ),
        labelMedium = TextStyle(
            fontFamily = VietnameseBodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5 * s).sp,
            lineHeight = (15 * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = MetroNumberFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5 * s).sp,
            lineHeight = (13 * s).sp
        )
    )
}
