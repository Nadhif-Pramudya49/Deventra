package com.deventra.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val DeventraLightColorScheme = lightColorScheme(
    primary = DeventraColors.Primary,
    onPrimary = DeventraColors.OnPrimary,
    primaryContainer = DeventraColors.PrimaryContainer,
    onPrimaryContainer = DeventraColors.OnPrimaryContainer,
    inversePrimary = DeventraColors.InversePrimary,
    secondary = DeventraColors.Secondary,
    onSecondary = DeventraColors.OnSecondary,
    secondaryContainer = DeventraColors.SecondaryContainer,
    onSecondaryContainer = DeventraColors.OnSecondaryContainer,
    tertiary = DeventraColors.Tertiary,
    onTertiary = DeventraColors.OnTertiary,
    tertiaryContainer = DeventraColors.TertiaryContainer,
    onTertiaryContainer = DeventraColors.OnTertiaryContainer,
    background = DeventraColors.Background,
    onBackground = DeventraColors.OnBackground,
    surface = DeventraColors.Surface,
    onSurface = DeventraColors.OnSurface,
    surfaceVariant = DeventraColors.SurfaceVariant,
    onSurfaceVariant = DeventraColors.OnSurfaceVariant,
    surfaceContainerLowest = DeventraColors.SurfaceContainerLowest,
    surfaceContainerLow = DeventraColors.SurfaceContainerLow,
    surfaceContainer = DeventraColors.SurfaceContainer,
    surfaceContainerHigh = DeventraColors.SurfaceContainerHigh,
    surfaceContainerHighest = DeventraColors.SurfaceContainerHighest,
    inverseSurface = DeventraColors.InverseSurface,
    inverseOnSurface = DeventraColors.InverseOnSurface,
    outline = DeventraColors.Outline,
    outlineVariant = DeventraColors.OutlineVariant,
    error = DeventraColors.Error,
    onError = DeventraColors.OnError,
    errorContainer = DeventraColors.ErrorContainer,
    onErrorContainer = DeventraColors.OnErrorContainer
)

val LocalDeventraTypography = staticCompositionLocalOf { DefaultDeventraTypography }
val LocalDeventraSpacing = staticCompositionLocalOf { DefaultDeventraSpacing }
val LocalDeventraDimensions = staticCompositionLocalOf { DefaultDeventraDimensions }
val LocalDeventraElevation = staticCompositionLocalOf { DefaultDeventraElevation }

object DeventraThemeTokens {
    val typography: DeventraTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalDeventraTypography.current

    val spacing: DeventraSpacingTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalDeventraSpacing.current

    val dimensions: DeventraDimensionTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalDeventraDimensions.current

    val elevation: DeventraElevationTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalDeventraElevation.current
}

/**
 * Tema resmi Deventra UII dalam Light Mode ketat sesuai DESIGN.md.
 */
@Composable
fun DeventraTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalDeventraTypography provides DefaultDeventraTypography,
        LocalDeventraSpacing provides DefaultDeventraSpacing,
        LocalDeventraDimensions provides DefaultDeventraDimensions,
        LocalDeventraElevation provides DefaultDeventraElevation
    ) {
        MaterialTheme(
            colorScheme = DeventraLightColorScheme,
            typography = DeventraMaterialTypography,
            shapes = DeventraMaterialShapes,
            content = content
        )
    }
}
