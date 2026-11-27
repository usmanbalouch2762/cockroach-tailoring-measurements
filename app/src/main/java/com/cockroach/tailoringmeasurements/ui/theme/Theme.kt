package com.cockroach.tailoringmeasurements.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Naap Nama theme — deep emerald #0E3B2E + antique brass #C59B27
// on warm paper #FAF7F0. Full dark mode uses the same emerald/brass
// on a deep emerald ground.
private val NaapNamaLight = lightColorScheme(
    primary = Emerald,
    onPrimary = PaperWarm,
    primaryContainer = EmeraldSurfaceLight,
    onPrimaryContainer = PaperWarm,
    secondary = BrassDark,
    onSecondary = PaperWarm,
    tertiary = Brass,
    background = PaperWarm,
    onBackground = Ink,
    surface = PaperCard,
    onSurface = Ink,
    surfaceVariant = PaperWarm,
    onSurfaceVariant = MutedInk,
    error = DangerRed,
)

private val NaapNamaDark = darkColorScheme(
    primary = Brass,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldSurface,
    onPrimaryContainer = DarkPaper,
    secondary = BrassLight,
    onSecondary = EmeraldDeep,
    tertiary = Brass,
    background = EmeraldDeep,
    onBackground = DarkPaper,
    surface = EmeraldSurface,
    onSurface = DarkPaper,
    surfaceVariant = EmeraldSurfaceLight,
    onSurfaceVariant = BrassLight,
    error = Color(0xFFFF8A80),
)

@Composable
fun CockroachTailoringTheme(
    urdu: Boolean = false,
    dark: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) NaapNamaDark else NaapNamaLight,
        typography = if (urdu) UrduTypography else Typography,
        content = content,
    )
}
