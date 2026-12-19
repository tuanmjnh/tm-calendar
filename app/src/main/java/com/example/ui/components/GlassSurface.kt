package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.prefs.AppUiStyle
import com.example.ui.theme.LocalAppThemeConfig

/**
 * Danh mục nền dựng sẵn (lưu theo URI "builtin:<id>" để không cần đổi schema DataStore).
 */
data class BuiltinWallpaperOption(
    val uri: String?,
    val labelVi: String,
    @DrawableRes val drawableRes: Int? = null,
    val gradTop: Color? = null,
    val gradBottom: Color? = null,
    val isLightTone: Boolean = false
)

val builtinWallpaperOptions: List<BuiltinWallpaperOption> = listOf(
    BuiltinWallpaperOption(
        uri = null,
        labelVi = "Theo Theme"
    ),
    BuiltinWallpaperOption(
        uri = "builtin:linear_obsidian",
        labelVi = "Obsidian Linear",
        drawableRes = R.drawable.bg_linear_obsidian_1797672831546,
        isLightTone = false
    ),
    BuiltinWallpaperOption(
        uri = "builtin:aurora_jade",
        labelVi = "Cực quang ngọc",
        drawableRes = R.drawable.bg_aurora_jade_1797672832839,
        isLightTone = false
    ),
    BuiltinWallpaperOption(
        uri = "builtin:dawn_paper",
        labelVi = "Ánh sáng sớm",
        drawableRes = R.drawable.bg_dawn_paper_1797672832879,
        isLightTone = true
    ),
    BuiltinWallpaperOption(
        uri = "builtin:crimson_silk",
        labelVi = "Lụa đỏ tết",
        drawableRes = R.drawable.bg_crimson_silk_1797672844408,
        isLightTone = false
    ),
    BuiltinWallpaperOption(
        uri = "builtin:grad_indigo",
        labelVi = "Đêm chàm",
        gradTop = Color(0xFF06091A),
        gradBottom = Color(0xFF131D3B),
        isLightTone = false
    ),
    BuiltinWallpaperOption(
        uri = "builtin:grad_pearl",
        labelVi = "Sương ngọc trai",
        gradTop = Color(0xFFF6F8FC),
        gradBottom = Color(0xFFE3EAF4),
        isLightTone = true
    )
)

/**
 * Bề mặt thẻ đa phong cách theo [AppUiStyle], ưu tiên tốc độ dựng hình mượt (loại bỏ shadow nặng
 * trong danh sách cuộn, dùng hairline viền kính phẳng sắc nét và Brush được remember):
 * - LINEAR_GLASS: Linear Flat Glassmorphism (viền mảnh sáng cạnh trên, tương phản cao Dark/Light).
 * - BENTO_UI: Khối hộp Bento gọn gàng, bề mặt đồng nhất mịn, viền sạch.
 * - METRO_FLAT: Ô phẳng sắc nét độ tương phản cao.
 * - MATERIAL_TONAL: Bề mặt dịu Material 3 có nâng khối nhẹ.
 * - EDITORIAL_PAPER: Nền mờ thanh lịch kèm vạch nhấn trên.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    tintColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    isElevatedModal: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalAppThemeConfig.current
    val isDark = config.isDark
    val opacity = config.glassOpacityFraction
    val style = config.uiStyle
    val shape = config.cardShape
    val effectiveBorderWidth = borderWidth ?: config.borderWidthDp.dp
    val borderAlpha = config.borderOpacityFraction
    val highlight = config.glassHighlightFraction

    val baseFill: Color = tintColor ?: when (style) {
        AppUiStyle.LINEAR_GLASS -> if (isDark) {
            val alpha = if (isElevatedModal) 0.96f else (0.34f + opacity * 0.56f).coerceIn(0.36f, 0.94f)
            if (config.isAmoled) Color(0xFF0A0F18).copy(alpha = alpha) else Color(0xFF0E1525).copy(alpha = alpha)
        } else {
            val alpha = if (isElevatedModal) 0.98f else (0.58f + opacity * 0.36f).coerceIn(0.60f, 0.96f)
            Color(0xFFFFFFFF).copy(alpha = alpha)
        }
        AppUiStyle.BENTO_UI -> if (isDark) {
            val alpha = if (isElevatedModal) 0.97f else (0.58f + opacity * 0.36f).coerceIn(0.58f, 0.96f)
            if (config.isAmoled) Color(0xFF0D1017).copy(alpha = alpha) else Color(0xFF131926).copy(alpha = alpha)
        } else {
            val alpha = if (isElevatedModal) 0.99f else (0.76f + opacity * 0.22f).coerceIn(0.76f, 0.98f)
            Color(0xFFFDFEFF).copy(alpha = alpha)
        }
        AppUiStyle.MATERIAL_TONAL -> if (isDark) {
            if (config.isAmoled) Color(0xFF121620).copy(alpha = 0.96f) else Color(0xFF152033).copy(alpha = 0.96f)
        } else {
            Color(0xFFFFFFFF).copy(alpha = 0.98f)
        }
        AppUiStyle.EDITORIAL_PAPER -> if (isDark) {
            Color(0xFF101722).copy(alpha = 0.94f)
        } else {
            Color(0xFFFFFDF9).copy(alpha = 0.98f)
        }
        AppUiStyle.METRO_FLAT -> if (isDark) {
            val alpha = if (isElevatedModal) 0.96f else (0.40f + opacity * 0.54f).coerceIn(0.42f, 0.95f)
            if (config.isAmoled) Color(0xFF0B0F17).copy(alpha = alpha) else Color(0xFF0F1B2E).copy(alpha = alpha)
        } else {
            val alpha = if (isElevatedModal) 0.98f else (0.64f + opacity * 0.32f).coerceIn(0.66f, 0.96f)
            Color.White.copy(alpha = alpha)
        }
    }

    val sheenBrush: Brush? = remember(style, isDark, highlight) {
        if (highlight <= 0.01f) {
            null
        } else when (style) {
            AppUiStyle.LINEAR_GLASS -> if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f * highlight),
                        Color.White.copy(alpha = 0.02f * highlight),
                        Color.Black.copy(alpha = 0.16f * highlight)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f * highlight),
                        Color.White.copy(alpha = 0.14f * highlight),
                        Color(0xFF94A3B8).copy(alpha = 0.10f * highlight)
                    )
                )
            }
            AppUiStyle.BENTO_UI -> if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.09f * highlight),
                        Color.Transparent
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f * highlight),
                        Color(0xFFE2E8F0).copy(alpha = 0.12f * highlight)
                    )
                )
            }
            AppUiStyle.METRO_FLAT -> Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color.White.copy(alpha = 0.10f * highlight), Color.Transparent)
                } else {
                    listOf(Color.White.copy(alpha = 0.45f * highlight), Color.Transparent)
                }
            )
            AppUiStyle.MATERIAL_TONAL, AppUiStyle.EDITORIAL_PAPER -> null
        }
    }

    val accentForRim = config.accent
    val borderStroke: BorderStroke? = remember(
        style,
        isDark,
        borderColor,
        effectiveBorderWidth,
        borderAlpha,
        highlight,
        accentForRim
    ) {
        if (effectiveBorderWidth <= 0.01.dp) {
            null
        } else if (borderColor != null) {
            BorderStroke(effectiveBorderWidth, borderColor)
        } else when (style) {
            AppUiStyle.LINEAR_GLASS -> {
                val topAlpha = (borderAlpha + 0.24f * highlight).coerceIn(0f, 0.90f)
                val midAlpha = (borderAlpha * 0.72f).coerceIn(0f, 0.75f)
                val botAlpha = (borderAlpha * 0.55f).coerceIn(0f, 0.65f)
                val rimColors = if (isDark) {
                    listOf(
                        Color.White.copy(alpha = topAlpha),
                        accentForRim.copy(alpha = midAlpha),
                        Color.White.copy(alpha = botAlpha)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = (0.70f + 0.25f * highlight).coerceAtMost(0.96f)),
                        Color(0xFF0F172A).copy(alpha = (borderAlpha * 0.95f).coerceAtMost(0.55f)),
                        Color(0xFF0F172A).copy(alpha = (borderAlpha * 0.72f).coerceAtMost(0.45f))
                    )
                }
                BorderStroke(effectiveBorderWidth, Brush.linearGradient(colors = rimColors))
            }
            AppUiStyle.BENTO_UI -> BorderStroke(
                effectiveBorderWidth,
                if (isDark) {
                    Color.White.copy(alpha = (borderAlpha * 0.90f).coerceIn(0f, 0.65f))
                } else {
                    Color(0xFF0F172A).copy(alpha = (borderAlpha * 0.85f).coerceIn(0f, 0.50f))
                }
            )
            AppUiStyle.MATERIAL_TONAL -> BorderStroke(
                effectiveBorderWidth,
                if (isDark) Color.White.copy(alpha = borderAlpha) else Color(0xFF0F172A).copy(alpha = borderAlpha * 0.85f)
            )
            AppUiStyle.EDITORIAL_PAPER -> BorderStroke(
                effectiveBorderWidth,
                if (isDark) Color.White.copy(alpha = borderAlpha) else Color(0xFF0F172A).copy(alpha = borderAlpha)
            )
            AppUiStyle.METRO_FLAT -> BorderStroke(
                effectiveBorderWidth,
                if (isDark) Color.White.copy(alpha = borderAlpha) else Color(0xFF0F172A).copy(alpha = borderAlpha)
            )
        }
    }

    val topSpecularBrush: Brush? = remember(style, isDark, highlight) {
        if ((style == AppUiStyle.LINEAR_GLASS || style == AppUiStyle.BENTO_UI) && highlight > 0.05f) {
            val peakAlpha = if (isDark) (0.58f * highlight) else (0.90f * highlight)
            Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = peakAlpha.coerceIn(0f, 0.95f)),
                    Color.Transparent
                )
            )
        } else null
    }

    // Chỉ dùng elevation nhẹ cho modal hoặc Material Tonal để tối ưu GPU 60/120fps khi cuộn / chuyển trang
    val shadowModifier = when {
        isElevatedModal -> Modifier.shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.52f else 0.16f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.14f)
        )
        style == AppUiStyle.MATERIAL_TONAL -> Modifier.shadow(
            elevation = 2.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.30f else 0.08f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.24f else 0.08f)
        )
        else -> Modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(shadowModifier)
            .clip(shape)
            .background(baseFill, shape)
            .then(clickableModifier)
            .then(if (borderStroke != null) Modifier.border(borderStroke, shape) else Modifier)
    ) {
        if (sheenBrush != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(sheenBrush)
            )
        }

        // Đường nhấn trên thanh lịch cho phong cách Tạp Chí
        if (style == AppUiStyle.EDITORIAL_PAPER && borderColor == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
                    .background(config.accent.copy(alpha = 0.85f))
            )
        }

        // Hairline phản xạ kính cạnh trên cho Linear Flat Glassmorphism & Bento UI
        if (topSpecularBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(topSpecularBrush)
            )
        }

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
 * Nền toàn màn hình chuyển sắc mượt (remembered Brush), hỗ trợ thư viện ảnh nền mẫu
 * "builtin:<id>" và ảnh nền Photo Picker tuỳ chỉnh với scrim cân bằng độ tương phản.
 */
@Composable
fun MetroGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalAppThemeConfig.current
    val customUri = config.settings.customBackgroundUri

    val builtin = remember(customUri) {
        if (customUri != null && customUri.startsWith("builtin:")) {
            builtinWallpaperOptions.firstOrNull { it.uri == customUri }
        } else null
    }

    val defaultGradientBrush = remember(config.bgTop, config.bgBottom) {
        Brush.verticalGradient(colors = listOf(config.bgTop, config.bgBottom))
    }

    val builtinGradientBrush = remember(builtin) {
        if (builtin?.gradTop != null && builtin.gradBottom != null) {
            Brush.verticalGradient(colors = listOf(builtin.gradTop, builtin.gradBottom))
        } else null
    }

    Box(
        modifier = modifier.background(builtinGradientBrush ?: defaultGradientBrush)
    ) {
        when {
            builtin?.drawableRes != null -> {
                Image(
                    painter = painterResource(id = builtin.drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                val scrimColor = if (config.isDark) {
                    Color(0xFF04070F).copy(alpha = 0.54f)
                } else {
                    Color(0xFFF8FAFC).copy(alpha = if (builtin.isLightTone) 0.42f else 0.72f)
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(scrimColor)
                )
            }
            builtinGradientBrush != null -> {
                val scrimColor = if (config.isDark && builtin?.isLightTone == true) {
                    Color(0xFF04070F).copy(alpha = 0.68f)
                } else if (!config.isDark && builtin?.isLightTone == false) {
                    Color(0xFFF8FAFC).copy(alpha = 0.74f)
                } else Color.Transparent
                if (scrimColor != Color.Transparent) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(scrimColor)
                    )
                }
            }
            !customUri.isNullOrBlank() -> {
                AsyncImage(
                    model = customUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                val scrimColor = if (config.isDark) {
                    Color(0xFF040914).copy(alpha = 0.72f)
                } else {
                    Color(0xFFF8FAFC).copy(alpha = 0.78f)
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(scrimColor)
                )
            }
            (config.uiStyle == AppUiStyle.LINEAR_GLASS || config.uiStyle == AppUiStyle.BENTO_UI) && !config.isAmoled -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val orbAlphaPrimary = if (config.isDark) 0.28f else 0.18f
                    val orbAlphaSecondary = if (config.isDark) 0.22f else 0.14f
                    val c1 = Offset(size.width * 0.16f, size.height * 0.14f)
                    val c2 = Offset(size.width * 0.86f, size.height * 0.80f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(config.accent.copy(alpha = orbAlphaPrimary), Color.Transparent),
                            center = c1,
                            radius = size.minDimension * 0.82f
                        ),
                        center = c1,
                        radius = size.minDimension * 0.82f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(config.secondaryAccent.copy(alpha = orbAlphaSecondary), Color.Transparent),
                            center = c2,
                            radius = size.minDimension * 0.78f
                        ),
                        center = c2,
                        radius = size.minDimension * 0.78f
                    )
                }
            }
        }
        content()
    }
}
