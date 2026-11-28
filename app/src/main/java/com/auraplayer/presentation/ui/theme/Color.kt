package com.auraplayer.presentation.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Light Theme Colors (from design/tokens.json)
// =============================================================================
object LightColors {
    // Backgrounds
    val Bg = Color(0xFFFAFAFA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFFFFFFF)
    val SurfaceContainer = Color(0xFFF5F5F5)
    val SurfaceVariant = Color(0xFFEEEEEE)

    // Borders
    val Border = Color(0xFFE0E0E0)
    val BorderInput = Color(0xFFBDBDBD)
    val BorderFocus = Color(0xFF1DB954)

    // Text
    val Text = Color(0xFF121212)
    val TextSecondary = Color(0xFF424242)
    val TextTertiary = Color(0xFF757575)
    val TextDisabled = Color(0xFF9E9E9E)
    val TextInverse = Color(0xFFFFFFFF)

    // Accent (Brand Green)
    val Accent = Color(0xFF1DB954)
    val AccentHover = Color(0xFF1ED760)
    val AccentPressed = Color(0xFF1AA34A)
    val AccentContainer = Color(0xFFE8F5E9)
    val OnAccent = Color(0xFFFFFFFF)

    // Semantic
    val Danger = Color(0xFFB71C1C)
    val DangerContainer = Color(0xFFFDEDEC)
    val OnDanger = Color(0xFFFFFFFF)
    val Success = Color(0xFF2E7D32)
    val SuccessContainer = Color(0xFFE8F5E9)
    val Warning = Color(0xFFF57F17)
    val WarningContainer = Color(0xFFFFF8E1)

    // Overlays
    val Scrim = Color(0x99000000)
    val Overlay = Color(0xDD000000)
}

// =============================================================================
// Dark Theme Colors (from design/tokens.json)
// =============================================================================
object DarkColors {
    // Backgrounds
    val Bg = Color(0xFF0A0A0A)
    val Surface = Color(0xFF141414)
    val SurfaceElevated = Color(0xFF1C1C1C)
    val SurfaceContainer = Color(0xFF1E1E1E)
    val SurfaceVariant = Color(0xFF2A2A2A)

    // Borders
    val Border = Color(0xFF626262)
    val BorderInput = Color(0xFF7A7A7A)
    val BorderFocus = Color(0xFF1ED760)

    // Text
    val Text = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB3B3B3)
    val TextTertiary = Color(0xFF808080)
    val TextDisabled = Color(0xFF5A5A5A)
    val TextInverse = Color(0xFF0A0A0A)

    // Accent
    val Accent = Color(0xFF1ED760)
    val AccentHover = Color(0xFF2EF770)
    val AccentPressed = Color(0xFF1DB954)
    val AccentContainer = Color(0xFF1B3A24)
    val OnAccent = Color(0xFF0A0A0A)

    // Semantic
    val Danger = Color(0xFFC62828)
    val DangerContainer = Color(0xFFFCE4EC)
    val OnDanger = Color(0xFFFFFFFF)
    val Success = Color(0xFF4CAF50)
    val SuccessContainer = Color(0xFF1B3A1B)
    val Warning = Color(0xFFFFB300)
    val WarningContainer = Color(0xFF3A300D)

    // Overlays
    val Scrim = Color(0xCC000000)
    val Overlay = Color(0xEE000000)
}

// =============================================================================
// AMOLED Theme Colors (from design/tokens.json)
// =============================================================================
object AmoledColors {
    // Backgrounds
    val Bg = Color(0xFF000000)
    val Surface = Color(0xFF0A0A0A)
    val SurfaceElevated = Color(0xFF121212)
    val SurfaceContainer = Color(0xFF181818)
    val SurfaceVariant = Color(0xFF222222)

    // Borders
    val Border = Color(0xFF585858)
    val BorderInput = Color(0xFF6E6E6E)
    val BorderFocus = Color(0xFF1ED760)

    // Text
    val Text = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB3B3B3)
    val TextTertiary = Color(0xFF808080)
    val TextDisabled = Color(0xFF5A5A5A)
    val TextInverse = Color(0xFF000000)

    // Accent
    val Accent = Color(0xFF1ED760)
    val AccentHover = Color(0xFF2EF770)
    val AccentPressed = Color(0xFF1DB954)
    val AccentContainer = Color(0xFF142818)
    val OnAccent = Color(0xFF000000)

    // Semantic
    val Danger = Color(0xFFC62828)
    val DangerContainer = Color(0xFFF8E8EB)
    val OnDanger = Color(0xFFFFFFFF)
    val Success = Color(0xFF4CAF50)
    val SuccessContainer = Color(0xFF142814)
    val Warning = Color(0xFFFFB300)
    val WarningContainer = Color(0xFF2A240A)

    // Overlays
    val Scrim = Color(0xCC000000)
    val Overlay = Color(0xFF000000)
}

// =============================================================================
// Unified Color Scheme for Material3
// =============================================================================
data class AuraColorScheme(
    // Backgrounds
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceContainer: Color,
    val surfaceVariant: Color,

    // Borders
    val border: Color,
    val borderInput: Color,
    val borderFocus: Color,

    // Text
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val onSurfaceDisabled: Color,
    val inverseOnSurface: Color,

    // Accent
    val primary: Color,
    val primaryHover: Color,
    val primaryPressed: Color,
    val primaryContainer: Color,
    val onPrimary: Color,

    // Semantic
    val error: Color,
    val errorContainer: Color,
    val onError: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,

    // Overlays
    val scrim: Color,
    val overlay: Color,
) {
    companion object {
        fun light() = AuraColorScheme(
            background = LightColors.Bg,
            surface = LightColors.Surface,
            surfaceElevated = LightColors.SurfaceElevated,
            surfaceContainer = LightColors.SurfaceContainer,
            surfaceVariant = LightColors.SurfaceVariant,
            border = LightColors.Border,
            borderInput = LightColors.BorderInput,
            borderFocus = LightColors.BorderFocus,
            onBackground = LightColors.Text,
            onSurface = LightColors.Text,
            onSurfaceVariant = LightColors.TextSecondary,
            onSurfaceDisabled = LightColors.TextDisabled,
            inverseOnSurface = LightColors.TextInverse,
            primary = LightColors.Accent,
            primaryHover = LightColors.AccentHover,
            primaryPressed = LightColors.AccentPressed,
            primaryContainer = LightColors.AccentContainer,
            onPrimary = LightColors.OnAccent,
            error = LightColors.Danger,
            errorContainer = LightColors.DangerContainer,
            onError = LightColors.OnDanger,
            success = LightColors.Success,
            successContainer = LightColors.SuccessContainer,
            warning = LightColors.Warning,
            warningContainer = LightColors.WarningContainer,
            scrim = LightColors.Scrim,
            overlay = LightColors.Overlay,
        )

        fun dark() = AuraColorScheme(
            background = DarkColors.Bg,
            surface = DarkColors.Surface,
            surfaceElevated = DarkColors.SurfaceElevated,
            surfaceContainer = DarkColors.SurfaceContainer,
            surfaceVariant = DarkColors.SurfaceVariant,
            border = DarkColors.Border,
            borderInput = DarkColors.BorderInput,
            borderFocus = DarkColors.BorderFocus,
            onBackground = DarkColors.Text,
            onSurface = DarkColors.Text,
            onSurfaceVariant = DarkColors.TextSecondary,
            onSurfaceDisabled = DarkColors.TextDisabled,
            inverseOnSurface = DarkColors.TextInverse,
            primary = DarkColors.Accent,
            primaryHover = DarkColors.AccentHover,
            primaryPressed = DarkColors.AccentPressed,
            primaryContainer = DarkColors.AccentContainer,
            onPrimary = DarkColors.OnAccent,
            error = DarkColors.Danger,
            errorContainer = DarkColors.DangerContainer,
            onError = DarkColors.OnDanger,
            success = DarkColors.Success,
            successContainer = DarkColors.SuccessContainer,
            warning = DarkColors.Warning,
            warningContainer = DarkColors.WarningContainer,
            scrim = DarkColors.Scrim,
            overlay = DarkColors.Overlay,
        )

        fun amoled() = AuraColorScheme(
            background = AmoledColors.Bg,
            surface = AmoledColors.Surface,
            surfaceElevated = AmoledColors.SurfaceElevated,
            surfaceContainer = AmoledColors.SurfaceContainer,
            surfaceVariant = AmoledColors.SurfaceVariant,
            border = AmoledColors.Border,
            borderInput = AmoledColors.BorderInput,
            borderFocus = AmoledColors.BorderFocus,
            onBackground = AmoledColors.Text,
            onSurface = AmoledColors.Text,
            onSurfaceVariant = AmoledColors.TextSecondary,
            onSurfaceDisabled = AmoledColors.TextDisabled,
            inverseOnSurface = AmoledColors.TextInverse,
            primary = AmoledColors.Accent,
            primaryHover = AmoledColors.AccentHover,
            primaryPressed = AmoledColors.AccentPressed,
            primaryContainer = AmoledColors.AccentContainer,
            onPrimary = AmoledColors.OnAccent,
            error = AmoledColors.Danger,
            errorContainer = AmoledColors.DangerContainer,
            onError = AmoledColors.OnDanger,
            success = AmoledColors.Success,
            successContainer = AmoledColors.SuccessContainer,
            warning = AmoledColors.Warning,
            warningContainer = AmoledColors.WarningContainer,
            scrim = AmoledColors.Scrim,
            overlay = AmoledColors.Overlay,
        )
    }
}

// =============================================================================
// Extension for easy access in composables
// =============================================================================
@Composable
fun auraColors(): AuraColorScheme {
    val isSystemInDarkTheme = androidx.compose.material3.isSystemInDarkTheme()
    val themePreference = androidx.compose.material3.LocalContentColor.current // placeholder, will use SettingsViewModel
    // TODO: Read from SettingsViewModel/DataStore
    return if (isSystemInDarkTheme) AuraColorScheme.dark() else AuraColorScheme.light()
}