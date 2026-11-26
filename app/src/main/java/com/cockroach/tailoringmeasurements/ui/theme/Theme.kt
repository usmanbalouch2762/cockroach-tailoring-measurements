package com.cockroach.tailoringmeasurements.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Ivory,
    primaryContainer = SoftGreenBg,
    onPrimaryContainer = DeepGreen,
    secondary = GoldDark,
    onSecondary = Ivory,
    tertiary = Gold,
    background = Ivory,
    onBackground = Ink,
    surface = IvoryCard,
    onSurface = Ink,
    surfaceVariant = SoftGreenBg,
    onSurfaceVariant = MutedGreen,
    error = DangerRed,
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = DeepGreenDark,
    primaryContainer = DeepGreenSurface,
    onPrimaryContainer = Ivory,
    secondary = Gold,
    onSecondary = DeepGreenDark,
    tertiary = Gold,
    background = DeepGreenDark,
    onBackground = Ivory,
    surface = DeepGreenSurface,
    onSurface = Ivory,
    surfaceVariant = DeepGreen,
    onSurfaceVariant = Ivory,
    error = DangerRed,
)

@Composable
fun CockroachTailoringTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
