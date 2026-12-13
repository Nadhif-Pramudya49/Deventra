package com.deventra.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class DeventraSpacingTokens(
    val spaceXs: Dp = 4.dp,
    val spaceSm: Dp = 8.dp,
    val spaceMd: Dp = 16.dp,
    val gutter: Dp = 16.dp,
    val margin: Dp = 20.dp,
    val spaceLg: Dp = 24.dp,
    val spaceXl: Dp = 32.dp
)

@Immutable
data class DeventraDimensionTokens(
    val buttonHeight: Dp = 48.dp,
    val inputHeight: Dp = 48.dp,
    val brandTopBarHeight: Dp = 56.dp,
    val navyTopBarHeight: Dp = 64.dp,
    val compactEventCardWidth: Dp = 288.dp,
    val borderWidth: Dp = 1.dp
)

@Immutable
data class DeventraElevationTokens(
    val none: Dp = 0.dp,
    val card: Dp = 0.dp,
    val topBar: Dp = 2.dp,
    val bottomBar: Dp = 6.dp,
    val modal: Dp = 8.dp
)

val DefaultDeventraSpacing = DeventraSpacingTokens()
val DefaultDeventraDimensions = DeventraDimensionTokens()
val DefaultDeventraElevation = DeventraElevationTokens()
