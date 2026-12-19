package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.data.local.prefs.CornerRadiusStyle

val SquareShape = RoundedCornerShape(0.dp)

fun buildCardShape(cardRadiusDp: Int): Shape =
    RoundedCornerShape(cardRadiusDp.coerceIn(0, 32).dp)

fun buildControlShape(controlRadiusDp: Int): Shape =
    RoundedCornerShape(controlRadiusDp.coerceIn(0, 28).dp)

fun buildPillShape(controlRadiusDp: Int): Shape =
    if (controlRadiusDp >= 10) {
        RoundedCornerShape(percent = 50)
    } else {
        RoundedCornerShape(controlRadiusDp.coerceIn(0, 28).dp)
    }

fun buildAppShapes(cardRadiusDp: Int, controlRadiusDp: Int): Shapes {
    val card = RoundedCornerShape(cardRadiusDp.coerceIn(0, 32).dp)
    val control = RoundedCornerShape(controlRadiusDp.coerceIn(0, 28).dp)
    val small = RoundedCornerShape((controlRadiusDp * 0.75f).coerceIn(0f, 24f).dp)
    val extraLarge = RoundedCornerShape((cardRadiusDp + 4).coerceIn(0, 32).dp)
    return Shapes(
        extraSmall = small,
        small = control,
        medium = card,
        large = card,
        extraLarge = extraLarge
    )
}

fun buildCardShape(radiusStyle: CornerRadiusStyle): Shape = buildCardShape(radiusStyle.cardRadiusDp)
fun buildControlShape(radiusStyle: CornerRadiusStyle): Shape = buildControlShape(radiusStyle.controlRadiusDp)
fun buildPillShape(radiusStyle: CornerRadiusStyle): Shape = buildPillShape(radiusStyle.controlRadiusDp)
fun buildAppShapes(radiusStyle: CornerRadiusStyle): Shapes =
    buildAppShapes(radiusStyle.cardRadiusDp, radiusStyle.controlRadiusDp)

val AppShapes = buildAppShapes(0, 0)
