
package com.kelompok2.hydratrack.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kelompok2.hydratrack.R

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

private val DefaultTypography = Typography()

val Typography = DefaultTypography.copy(

    // Display
    displayLarge = DefaultTypography.displayLarge.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    displayMedium = DefaultTypography.displayMedium.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    displaySmall = DefaultTypography.displaySmall.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    // Headline
    headlineLarge = DefaultTypography.headlineLarge.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    headlineMedium = DefaultTypography.headlineMedium.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    headlineSmall = DefaultTypography.headlineSmall.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold
    ),

    // Title
    titleLarge = DefaultTypography.titleLarge.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),

    titleMedium = DefaultTypography.titleMedium.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),

    titleSmall = DefaultTypography.titleSmall.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium
    ),

    // Body
    bodyLarge = DefaultTypography.bodyLarge.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    bodyMedium = DefaultTypography.bodyMedium.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),

    bodySmall = DefaultTypography.bodySmall.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),

    // Label
    labelLarge = DefaultTypography.labelLarge.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium
    ),

    labelMedium = DefaultTypography.labelMedium.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium
    ),

    labelSmall = DefaultTypography.labelSmall.copy(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium
    )
)
