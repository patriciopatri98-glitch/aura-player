package com.auraplayer.presentation.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =============================================================================
// Typography Scale (from design/tokens.json)
// Font: Inter (sans), JetBrains Mono (mono)
// =============================================================================
object AuraTypography {

    // Font Families
    val Sans = FontFamily.Default // Will be replaced with Inter via font resource
    val Mono = FontFamily.Monospace // Will be replaced with JetBrains Mono

    // Display
    val DisplayLarge = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.dp,
        letterSpacing = -0.25.dp
    )
    val DisplayMedium = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.dp,
        letterSpacing = 0.dp
    )
    val DisplaySmall = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.dp,
        letterSpacing = 0.dp
    )

    // Headline
    val HeadlineLarge = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.dp,
        letterSpacing = 0.dp
    )
    val HeadlineMedium = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.dp,
        letterSpacing = 0.dp
    )
    val HeadlineSmall = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.dp,
        letterSpacing = 0.dp
    )

    // Title
    val TitleLarge = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.dp,
        letterSpacing = 0.dp
    )
    val TitleMedium = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.dp,
        letterSpacing = 0.15.dp
    )
    val TitleSmall = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.dp,
        letterSpacing = 0.1.dp
    )

    // Label
    val LabelLarge = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.dp,
        letterSpacing = 0.1.dp
    )
    val LabelMedium = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.dp,
        letterSpacing = 0.5.dp
    )
    val LabelSmall = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.dp,
        letterSpacing = 0.5.dp
    )

    // Body
    val BodyLarge = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.dp,
        letterSpacing = 0.15.dp
    )
    val BodyMedium = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.dp,
        letterSpacing = 0.25.dp
    )
    val BodySmall = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.dp,
        letterSpacing = 0.4.dp
    )

    // Caption / Overline
    val Caption = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.dp,
        letterSpacing = 0.4.dp
    )
    val Overline = TextStyle(
        fontFamily = Sans,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 16.dp,
        letterSpacing = 1.5.dp
    )

    // Numeric (monospace)
    val Numeric = TextStyle(
        fontFamily = Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.dp,
        letterSpacing = 0.25.dp
    )
}

// =============================================================================
// Material3 Typography Mapping
// =============================================================================
import androidx.compose.material3.Typography

val AuraTypographyM3 = Typography(
    displayLarge = AuraTypography.DisplayLarge,
    displayMedium = AuraTypography.DisplayMedium,
    displaySmall = AuraTypography.DisplaySmall,
    headlineLarge = AuraTypography.HeadlineLarge,
    headlineMedium = AuraTypography.HeadlineMedium,
    headlineSmall = AuraTypography.HeadlineSmall,
    titleLarge = AuraTypography.TitleLarge,
    titleMedium = AuraTypography.TitleMedium,
    titleSmall = AuraTypography.TitleSmall,
    labelLarge = AuraTypography.LabelLarge,
    labelMedium = AuraTypography.LabelMedium,
    labelSmall = AuraTypography.LabelSmall,
    bodyLarge = AuraTypography.BodyLarge,
    bodyMedium = AuraTypography.BodyMedium,
    bodySmall = AuraTypography.BodySmall,
)