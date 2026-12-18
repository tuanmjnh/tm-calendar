package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Toàn bộ thành phần UI sử dụng góc vuông 100% (0.dp) theo phong cách Metro + Glassmorphism.
 */
val SquareShape = RoundedCornerShape(0.dp)

val AppShapes = Shapes(
    extraSmall = SquareShape,
    small = SquareShape,
    medium = SquareShape,
    large = SquareShape,
    extraLarge = SquareShape
)
