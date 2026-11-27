package com.cockroach.tailoringmeasurements.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Paper book theme — ALWAYS light paper, day and night.
// A paper book is paper; there is no dark version of it.
private val PaperColors = lightColorScheme(
    primary = InkBlue,
    onPrimary = PaperCard,
    primaryContainer = RuledBlue,
    onPrimaryContainer = InkBlue,
    secondary = GoldDark,
    onSecondary = PaperCard,
    tertiary = Gold,
    background = PaperCream,
    onBackground = Ink,
    surface = PaperCard,
    onSurface = Ink,
    surfaceVariant = PaperCard,
    onSurfaceVariant = MutedInk,
    error = DangerRed,
)

@Composable
fun CockroachTailoringTheme(
    urdu: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PaperColors,
        typography = if (urdu) UrduTypography else Typography,
        content = content,
    )
}
