package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MigajaLightColorScheme = lightColorScheme(
    primary = EspressoBrown,
    onPrimary = Color.White,
    primaryContainer = CookieGold,
    onPrimaryContainer = EspressoBrown,
    secondary = CaramelAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftCreamSurface,
    onSecondaryContainer = EspressoBrown,
    tertiary = HealthyGreen,
    onTertiary = Color.White,
    tertiaryContainer = HealthyGreenContainer,
    onTertiaryContainer = EspressoBrown,
    background = CreamBackground,
    onBackground = EspressoBrown,
    surface = WarmSurface,
    onSurface = EspressoBrown,
    surfaceVariant = SoftCreamSurface,
    onSurfaceVariant = MutedCocoa,
    outline = EspressoBrown,
    outlineVariant = WarmSandBorder,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedContainer,
    onErrorContainer = DangerRed
)

val MigajaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MigajaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MigajaLightColorScheme,
        typography = MigajaTypography,
        shapes = MigajaShapes,
        content = content
    )
}
