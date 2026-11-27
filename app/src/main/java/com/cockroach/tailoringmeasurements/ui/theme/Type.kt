package com.cockroach.tailoringmeasurements.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cockroach.tailoringmeasurements.R

// Big, readable type — the user reads little English, so text stays large and clear.
val Typography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 25.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
)

// Nastaliq for Urdu script — bundled so it looks the same on every phone.
// Nastaliq is tall: line heights are generous so lines never overlap.
val NastaliqFamily = FontFamily(Font(R.font.noto_nastaliq_urdu))

val UrduTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 52.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 38.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 36.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 32.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 30.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = NastaliqFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 30.sp,
    ),
)
