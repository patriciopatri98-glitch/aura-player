package com.auraplayer.presentation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// =============================================================================
// Shape System (from design/tokens.json)
// =============================================================================
object AuraShapes {
    val None = RoundedCornerShape(0.dp)
    val Xs = RoundedCornerShape(4.dp)
    val Sm = RoundedCornerShape(8.dp)
    val Md = RoundedCornerShape(12.dp)
    val Lg = RoundedCornerShape(16.dp)
    val Xl = RoundedCornerShape(24.dp)
    val Full = RoundedCornerShape(9999.dp)
    val Pill = RoundedCornerShape(9999.dp)

    // Semantic
    val Button = RoundedCornerShape(24.dp)
    val Chip = RoundedCornerShape(16.dp)
    val Card = RoundedCornerShape(12.dp)
    val Sheet = RoundedCornerShape(16.dp)
    val Dialog = RoundedCornerShape(16.dp)
    val Input = RoundedCornerShape(8.dp)
    val Avatar = RoundedCornerShape(9999.dp)
    val Artwork = RoundedCornerShape(4.dp)
    val ArtworkLarge = RoundedCornerShape(8.dp)
    val Progress = RoundedCornerShape(2.dp)
    val Tooltip = RoundedCornerShape(8.dp)
}

// =============================================================================
// Material3 Shapes Mapping
// =============================================================================
val AuraShapesM3 = Shapes(
    extraSmall = AuraShapes.Xs,
    small = AuraShapes.Sm,
    medium = AuraShapes.Md,
    large = AuraShapes.Lg,
    extraLarge = AuraShapes.Xl,
)