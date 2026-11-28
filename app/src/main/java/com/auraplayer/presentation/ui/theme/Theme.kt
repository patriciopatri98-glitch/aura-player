package com.auraplayer.presentation.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.preferences.rxjava3.preferencesDataStore
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// =============================================================================
// Theme Enum
// =============================================================================
enum class AppTheme(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    AMOLED("amoled")
}

// =============================================================================
// Color Scheme Factories
// =============================================================================
private val LightColorScheme = lightColorScheme(
    // Primary (Accent)
    primary = LightColors.Accent,
    onPrimary = LightColors.OnAccent,
    primaryContainer = LightColors.AccentContainer,
    onPrimaryContainer = LightColors.Text,

    // Secondary
    secondary = LightColors.AccentHover,
    onSecondary = LightColors.OnAccent,
    secondaryContainer = LightColors.AccentContainer,
    onSecondaryContainer = LightColors.Text,

    // Tertiary
    tertiary = LightColors.Success,
    onTertiary = LightColors.OnAccent,
    tertiaryContainer = LightColors.SuccessContainer,
    onTertiaryContainer = LightColors.Text,

    // Error
    error = LightColors.Danger,
    onError = LightColors.OnDanger,
    errorContainer = LightColors.DangerContainer,
    onErrorContainer = LightColors.Text,

    // Background / Surface
    background = LightColors.Bg,
    onBackground = LightColors.Text,
    surface = LightColors.Surface,
    onSurface = LightColors.Text,
    surfaceVariant = LightColors.SurfaceVariant,
    onSurfaceVariant = LightColors.TextSecondary,
    outline = LightColors.Border,
    outlineVariant = LightColors.BorderInput,

    // Inverse
    inverseSurface = LightColors.SurfaceContainer,
    inverseOnSurface = LightColors.TextInverse,
    inversePrimary = LightColors.AccentHover,

    // Scrim
    scrim = LightColors.Scrim,
    shadow = LightColors.Scrim,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkColors.Accent,
    onPrimary = DarkColors.OnAccent,
    primaryContainer = DarkColors.AccentContainer,
    onPrimaryContainer = DarkColors.Text,

    secondary = DarkColors.AccentHover,
    onSecondary = DarkColors.OnAccent,
    secondaryContainer = DarkColors.AccentContainer,
    onSecondaryContainer = DarkColors.Text,

    tertiary = DarkColors.Success,
    onTertiary = DarkColors.OnAccent,
    tertiaryContainer = DarkColors.SuccessContainer,
    onTertiaryContainer = DarkColors.Text,

    error = DarkColors.Danger,
    onError = DarkColors.OnDanger,
    errorContainer = DarkColors.DangerContainer,
    onErrorContainer = DarkColors.Text,

    background = DarkColors.Bg,
    onBackground = DarkColors.Text,
    surface = DarkColors.Surface,
    onSurface = DarkColors.Text,
    surfaceVariant = DarkColors.SurfaceVariant,
    onSurfaceVariant = DarkColors.TextSecondary,
    outline = DarkColors.Border,
    outlineVariant = DarkColors.BorderInput,

    inverseSurface = DarkColors.SurfaceContainer,
    inverseOnSurface = DarkColors.TextInverse,
    inversePrimary = DarkColors.AccentHover,

    scrim = DarkColors.Scrim,
    shadow = DarkColors.Scrim,
)

private val AmoledColorScheme = darkColorScheme(
    primary = AmoledColors.Accent,
    onPrimary = AmoledColors.OnAccent,
    primaryContainer = AmoledColors.AccentContainer,
    onPrimaryContainer = AmoledColors.Text,

    secondary = AmoledColors.AccentHover,
    onSecondary = AmoledColors.OnAccent,
    secondaryContainer = AmoledColors.AccentContainer,
    onSecondaryContainer = AmoledColors.Text,

    tertiary = AmoledColors.Success,
    onTertiary = AmoledColors.OnAccent,
    tertiaryContainer = AmoledColors.SuccessContainer,
    onTertiaryContainer = AmoledColors.Text,

    error = AmoledColors.Danger,
    onError = AmoledColors.OnDanger,
    errorContainer = AmoledColors.DangerContainer,
    onErrorContainer = AmoledColors.Text,

    background = AmoledColors.Bg,
    onBackground = AmoledColors.Text,
    surface = AmoledColors.Surface,
    onSurface = AmoledColors.Text,
    surfaceVariant = AmoledColors.SurfaceVariant,
    onSurfaceVariant = AmoledColors.TextSecondary,
    outline = AmoledColors.Border,
    outlineVariant = AmoledColors.BorderInput,

    inverseSurface = AmoledColors.SurfaceContainer,
    inverseOnSurface = AmoledColors.TextInverse,
    inversePrimary = AmoledColors.AccentHover,

    scrim = AmoledColors.Scrim,
    shadow = AmoledColors.Scrim,
)

// =============================================================================
// Resolve Color Scheme based on AppTheme + System Theme
// =============================================================================
@Composable
fun resolveColorScheme(theme: AppTheme): androidx.compose.material3.ColorScheme {
    val isSystemDark = isSystemInDarkTheme()
    return when (theme) {
        AppTheme.SYSTEM -> if (isSystemDark) DarkColorScheme else LightColorScheme
        AppTheme.LIGHT -> LightColorScheme
        AppTheme.DARK -> DarkColorScheme
        AppTheme.AMOLED -> AmoledColorScheme
    }
}

// =============================================================================
// Main Theme Composable
// =============================================================================
@Composable
fun AuraPlayerTheme(
    theme: AppTheme = AppTheme.SYSTEM,
    content: @Composable () -> Unit
) {
    val colorScheme = resolveColorScheme(theme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AuraTypographyM3,
        shapes = AuraShapesM3,
        content = content
    )
}

// =============================================================================
// Helper Extensions
// =============================================================================
@Composable
fun auraColorScheme(): AuraColorScheme {
    val m3 = MaterialTheme.colorScheme
    // Map M3 ColorScheme to our AuraColorScheme for custom semantic colors
    // This is a simplified mapping - in practice you'd use the AuraColorScheme directly
    return AuraColorScheme(
        background = m3.background,
        surface = m3.surface,
        surfaceElevated = m3.surface.copy(alpha = 0.95f), // approximation
        surfaceContainer = m3.surfaceContainer,
        surfaceVariant = m3.surfaceVariant,
        border = m3.outline,
        borderInput = m3.outlineVariant,
        borderFocus = m3.primary,
        onBackground = m3.onBackground,
        onSurface = m3.onSurface,
        onSurfaceVariant = m3.onSurfaceVariant,
        onSurfaceDisabled = m3.onSurface.copy(alpha = 0.38f),
        inverseOnSurface = m3.inverseOnSurface,
        primary = m3.primary,
        primaryHover = m3.primary.copy(alpha = 0.9f),
        primaryPressed = m3.primary.copy(alpha = 0.8f),
        primaryContainer = m3.primaryContainer,
        onPrimary = m3.onPrimary,
        error = m3.error,
        errorContainer = m3.errorContainer,
        onError = m3.onError,
        success = m3.tertiary,
        successContainer = m3.tertiaryContainer,
        warning = m3.warning,
        warningContainer = m3.warningContainer,
        scrim = m3.scrim,
        overlay = m3.surface.copy(alpha = 0.9f),
    )
}