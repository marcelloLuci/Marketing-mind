package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoSoft,
    onPrimaryContainer = IndigoPrimaryDark,
    secondary = VioletSecondary,
    onSecondary = Color.White,
    secondaryContainer = VioletSoft,
    onSecondaryContainer = VioletSecondary,
    tertiary = SkyAccent,
    onTertiary = Color.White,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = SkyAccent,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Slate50,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Color(0xFFE9EEF5),
    surfaceContainerHighest = Slate200,
    outline = Slate300,
    outlineVariant = Slate200,
    error = RoseAccent,
    onError = Color.White,
    errorContainer = RoseContainer,
    onErrorContainer = RoseAccent,
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLightDark,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = IndigoTint,
    secondary = VioletLightDark,
    onSecondary = Color(0xFF2E1065),
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = VioletTint,
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = SkyDarkContainer,
    onTertiaryContainer = SkyContainer,
    background = Slate950,
    onBackground = Slate100,
    surface = DarkSurface,
    onSurface = Slate100,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = Color(0xFF060910),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF172032),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Slate700,
    outline = Slate600,
    outlineVariant = DarkOutline,
    error = Color(0xFFFDA4AF),
    onError = Color(0xFF4C0519),
    errorContainer = RoseDarkContainer,
    onErrorContainer = RoseContainer,
)

val MarketMindShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun MarketMindTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MarketMindTypography,
        shapes = MarketMindShapes,
        content = content
    )
}
