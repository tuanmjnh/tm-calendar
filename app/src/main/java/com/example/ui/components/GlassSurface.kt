package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalAppThemeConfig

/**
 * Bề mặt kính mờ góc vuông 0.dp theo phong cách Metro + Glassmorphism.
 * - Trên Android 12+ (API 31+): áp dụng lớp nền mờ phía sau nội dung (chữ bên trên vẫn sắc nét).
 * - Trên API thấp hơn hoặc khi giảm blur = 0: fallback bằng nền bán trong suốt + gradient chéo + viền mảnh 1dp.
 * - Luôn cung cấp LocalContentColor = onSurface để Text/Icon bên trong đọc rõ ở cả Dark/Light mode.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    tintColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    isElevatedModal: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val themeConfig = LocalAppThemeConfig.current
    val isDark = themeConfig.isDark
    val opacity = themeConfig.glassOpacityFraction
    val blurDp = (themeConfig.glassBlurFraction * 18f).dp

    val baseFill = tintColor ?: if (isDark) {
        val alpha = if (isElevatedModal) 0.94f else (opacity + 0.16f).coerceIn(0.22f, 0.92f)
        if (themeConfig.isAmoled) Color(0xFF0A0D14).copy(alpha = alpha) else Color(0xFF0E1B30).copy(alpha = alpha)
    } else {
        val alpha = if (isElevatedModal) 0.97f else (opacity + 0.44f).coerceIn(0.56f, 0.95f)
        Color.White.copy(alpha = alpha)
    }

    val highlightTop = if (isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        Color.White.copy(alpha = 0.55f)
    }
    val highlightBottom = if (isDark) {
        Color.Black.copy(alpha = 0.16f)
    } else {
        Color(0xFFCBD5E1).copy(alpha = 0.18f)
    }

    val resolvedBorder = borderColor ?: if (isDark) {
        Color.White.copy(alpha = 0.22f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.18f)
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(RectangleShape)
            .then(clickableModifier)
            .border(BorderStroke(borderWidth, resolvedBorder), RectangleShape)
    ) {
        // Lớp nền kính phía dưới — tách biệt để blur không làm mờ chữ nội dung
        val backdropModifier = if (!isElevatedModal && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0.5.dp) {
            Modifier
                .matchParentSize()
                .background(baseFill)
                .blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                .background(
                    Brush.linearGradient(
                        colors = listOf(highlightTop, Color.Transparent, highlightBottom)
                    )
                )
        } else {
            Modifier
                .matchParentSize()
                .background(baseFill)
                .background(
                    Brush.linearGradient(
                        colors = listOf(highlightTop, Color.Transparent, highlightBottom)
                    )
                )
        }

        Box(modifier = backdropModifier)

        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurface
        ) {
            Box(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Nền toàn màn hình chuyển sắc theo cài đặt/tiết khí hoặc ảnh người dùng chọn.
 */
@Composable
fun MetroGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalAppThemeConfig.current
    val customUri = config.settings.customBackgroundUri

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(config.bgTop, config.bgBottom)
            )
        )
    ) {
        if (!customUri.isNullOrBlank()) {
            AsyncImage(
                model = customUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Lớp phủ đảm bảo độ tương phản chữ đạt chuẩn WCAG
            val scrimColor = if (config.isDark) {
                Color(0xFF040914).copy(alpha = 0.62f)
            } else {
                Color(0xFFF8FAFC).copy(alpha = 0.68f)
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(scrimColor)
            )
        }
        content()
    }
}
