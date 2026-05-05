package com.ayan.electrocode.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Dark Color Scheme ────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    // Primary
    primary            = AccentPrimary,
    onPrimary          = OnAccentPrimary,
    primaryContainer   = AccentPrimaryMuted,
    onPrimaryContainer = TextPrimary,

    // Secondary
    secondary            = AccentSecondary,
    onSecondary          = OnAccentSecondary,
    secondaryContainer   = AccentSecondaryMuted,
    onSecondaryContainer = TextPrimary,

    // Background & Surface
    background       = EditorBackground,
    onBackground     = TextPrimary,
    surface          = EditorSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = EditorSurfaceVariant,
    onSurfaceVariant = TextSecondary,

    // Outline
    outline        = BorderDefault,
    outlineVariant = BorderDefault,

    // Error
    error   = StatusError,
    onError = OnAccentPrimary,

    // Inverse (for snackbars, etc.)
    inverseSurface   = TextPrimary,
    inverseOnSurface = TextInverse,
    inversePrimary   = AccentPrimary,
)

// ── Theme Entry Point ────────────────────────────────────────────────
@Composable
fun ElectroCodeTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Match status bar and navigation bar to editor background
            window.statusBarColor = EditorBackground.toArgb()
            window.navigationBarColor = EditorBackground.toArgb()
            // Light icons on dark background
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
