package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeConfig
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SplashGold = Color(0xFFF5B301)
private val SplashGoldLight = Color(0xFFFFD54F)
private val SplashNavyTop = Color(0xFF040B18)
private val SplashNavyBottom = Color(0xFF0A1D35)

/**
 * Màn hình khởi động Metro Glass Night với chuyển động:
 * - Khung vuông teal vẽ dần 4 cạnh quanh biểu trưng.
 * - Mặt trăng khuyết vàng + mặt trời 8 tia xoay nhẹ và toả sáng.
 * - Tiêu đề TM LỊCH VIỆT trượt nhẹ lên + thanh tiến trình quét ngang.
 */
@Composable
fun AppSplashOverlay(
    modifier: Modifier = Modifier
) {
    val accent = LocalAppThemeConfig.current.accent

    val frameProgress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.68f) }
    val emblemAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            frameProgress.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
        }
        launch {
            emblemAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            emblemScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            kotlinx.coroutines.delay(180)
            textAlpha.animateTo(1f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        }
        launch {
            kotlinx.coroutines.delay(180)
            textOffsetY.animateTo(0f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        }
        launch {
            kotlinx.coroutines.delay(120)
            barProgress.animateTo(1f, tween(durationMillis = 1000, easing = FastOutSlowInEasing))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val sunRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_rotation"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SplashNavyTop, SplashNavyBottom)))
            .semantics { contentDescription = "Đang khởi động TM Lịch Việt" },
        contentAlignment = Alignment.Center
    ) {
        // Ambient radial glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.58f * glowPulse
                ),
                center = Offset(size.width * 0.5f, size.height * 0.44f),
                radius = size.minDimension * 0.58f * glowPulse
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SplashGold.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.34f * glowPulse
                ),
                center = Offset(size.width * 0.5f, size.height * 0.44f),
                radius = size.minDimension * 0.34f * glowPulse
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Animated Metro frame + lunar-solar emblem matching the app icon
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .graphicsLayer {
                        scaleX = emblemScale.value
                        scaleY = emblemScale.value
                        alpha = emblemAlpha.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 10.dp.toPx()
                    val half = strokeW / 2f
                    val boxSize = size.width - strokeW

                    // Subtle dark backing tile inside frame
                    drawRect(
                        color = Color(0xFF061224).copy(alpha = 0.78f),
                        topLeft = Offset(half, half),
                        size = Size(boxSize, boxSize)
                    )

                    // Dim guide border
                    drawRect(
                        color = accent.copy(alpha = 0.20f),
                        topLeft = Offset(half, half),
                        size = Size(boxSize, boxSize),
                        style = Stroke(width = strokeW)
                    )

                    // Progressively drawn 4-side Metro square border
                    val perimeter = boxSize * 4f
                    val drawn = perimeter * frameProgress.value
                    val framePath = Path().apply {
                        moveTo(half, half)
                        lineTo(half + boxSize, half)
                        lineTo(half + boxSize, half + boxSize)
                        lineTo(half, half + boxSize)
                        close()
                    }
                    drawPath(
                        path = framePath,
                        color = accent,
                        style = Stroke(
                            width = strokeW,
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(drawn.coerceAtLeast(1f), perimeter),
                                phase = 0f
                            )
                        )
                    )

                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    // Golden crescent moon built from two overlapping circles using Path.Op.DIFFERENCE
                    val moonOuterR = size.width * 0.29f
                    val moonInnerR = size.width * 0.24f
                    val outerPath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                center = Offset(cx - size.width * 0.01f, cy - size.height * 0.02f),
                                radius = moonOuterR
                            )
                        )
                    }
                    val innerPath = Path().apply {
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                center = Offset(cx + size.width * 0.068f, cy - size.height * 0.075f),
                                radius = moonInnerR
                            )
                        )
                    }
                    val crescentPath = Path().apply {
                        op(outerPath, innerPath, androidx.compose.ui.graphics.PathOperation.Difference)
                    }
                    drawPath(
                        path = crescentPath,
                        brush = Brush.linearGradient(
                            colors = listOf(SplashGoldLight, SplashGold),
                            start = Offset(cx - moonOuterR, cy - moonOuterR),
                            end = Offset(cx + moonOuterR, cy + moonOuterR)
                        )
                    )

                    // Gently rotating 8-ray golden sun tucked into the crescent
                    val sunCenter = Offset(cx + size.width * 0.055f, cy - size.height * 0.06f)
                    val sunCoreR = size.width * 0.076f
                    val rayInnerR = sunCoreR * 1.24f
                    val rayOuterR = size.width * 0.175f
                    val rayHalfAngle = (PI / 17.0).toFloat()

                    rotate(degrees = sunRotation, pivot = sunCenter) {
                        for (i in 0 until 8) {
                            val angle = (i * PI / 4.0).toFloat()
                            val tip = Offset(
                                sunCenter.x + cos(angle) * rayOuterR,
                                sunCenter.y + sin(angle) * rayOuterR
                            )
                            val left = Offset(
                                sunCenter.x + cos(angle - rayHalfAngle) * rayInnerR,
                                sunCenter.y + sin(angle - rayHalfAngle) * rayInnerR
                            )
                            val right = Offset(
                                sunCenter.x + cos(angle + rayHalfAngle) * rayInnerR,
                                sunCenter.y + sin(angle + rayHalfAngle) * rayInnerR
                            )
                            val ray = Path().apply {
                                moveTo(tip.x, tip.y)
                                lineTo(left.x, left.y)
                                lineTo(right.x, right.y)
                                close()
                            }
                            drawPath(ray, color = SplashGold)
                        }
                    }

                    // Sun core
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SplashGoldLight, SplashGold),
                            center = sunCenter,
                            radius = sunCoreR
                        ),
                        radius = sunCoreR,
                        center = sunCenter
                    )

                    // Small bottom accent dot + dash matching the launcher icon
                    val glyphY = cy + size.height * 0.305f
                    drawCircle(
                        color = SplashGold,
                        radius = 3.2.dp.toPx(),
                        center = Offset(cx - 10.dp.toPx(), glyphY)
                    )
                    drawRect(
                        color = SplashGold,
                        topLeft = Offset(cx - 2.dp.toPx(), glyphY - 1.8.dp.toPx()),
                        size = Size(16.dp.toPx(), 3.6.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = "TM LỊCH VIỆT",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    color = Color(0xFFF8FAFC)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Âm Dương · Can Chi · Offline 100%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Sharp Metro 0.dp sweeping progress track
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress.value.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(listOf(accent, SplashGold))
                        )
                )
            }
        }
    }
}
