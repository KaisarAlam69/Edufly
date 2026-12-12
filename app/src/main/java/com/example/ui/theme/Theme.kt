package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GoldenButterLightColorScheme = lightColorScheme(
    primary = GoldenYellow,
    onPrimary = DarkChocolateBrown,
    primaryContainer = WarmButter,
    onPrimaryContainer = DarkChocolateBrown,
    secondary = SoftOrange,
    onSecondary = PureWhite,
    secondaryContainer = SoftButterTint,
    onSecondaryContainer = DarkChocolateBrown,
    tertiary = DeepGolden,
    onTertiary = DarkChocolateBrown,
    background = LightButterCream,
    onBackground = DarkChocolateBrown,
    surface = PureWhite,
    onSurface = DarkChocolateBrown,
    surfaceVariant = SoftButterTint,
    onSurfaceVariant = WarmCocoa,
    outline = DeepGolden,
    error = ButterError,
    onError = PureWhite,
    errorContainer = ButterErrorBg,
    onErrorContainer = ButterError
)

private val GoldenButterDarkColorScheme = darkColorScheme(
    primary = GoldenYellow,
    onPrimary = DarkChocolateBrown,
    primaryContainer = DarkCocoaSurfaceVariant,
    onPrimaryContainer = WarmButter,
    secondary = SoftOrange,
    onSecondary = DarkChocolateBrown,
    secondaryContainer = DarkCocoaSurfaceVariant,
    onSecondaryContainer = DarkCreamText,
    tertiary = DeepGolden,
    onTertiary = DarkChocolateBrown,
    background = DarkCocoaBg,
    onBackground = DarkCreamText,
    surface = DarkCocoaSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkCocoaSurfaceVariant,
    onSurfaceVariant = DarkWarmSubtext,
    outline = DeepGolden,
    error = ButterError,
    onError = PureWhite
)

val EduFlyShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EduFlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GoldenButterDarkColorScheme else GoldenButterLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = EduFlyTypography,
        shapes = EduFlyShapes,
        content = content
    )
}
