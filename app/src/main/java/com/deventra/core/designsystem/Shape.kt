package com.deventra.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object DeventraShapes {
    val Small = RoundedCornerShape(4.dp)
    val Medium = RoundedCornerShape(8.dp)
    val Control = RoundedCornerShape(10.dp)
    val Card = RoundedCornerShape(12.dp)
    val Large = RoundedCornerShape(16.dp)
    val Pill = CircleShape
}

val DeventraMaterialShapes = Shapes(
    extraSmall = DeventraShapes.Small,
    small = DeventraShapes.Medium,
    medium = DeventraShapes.Card,
    large = DeventraShapes.Large,
    extraLarge = DeventraShapes.Large
)
