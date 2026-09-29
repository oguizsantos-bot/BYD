package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val BydDarkColorScheme = darkColorScheme(
    primary = BydCyan,
    onPrimary = BydDarkBg,
    primaryContainer = BydSurfaceHighlight,
    onPrimaryContainer = BydCyan,
    secondary = BydBlue,
    onSecondary = BydTextPrimary,
    secondaryContainer = BydSurfaceVariant,
    onSecondaryContainer = BydCyanGlow,
    tertiary = BydEmerald,
    onTertiary = BydDarkBg,
    background = BydDarkBg,
    onBackground = BydTextPrimary,
    surface = BydSurface,
    onSurface = BydTextPrimary,
    surfaceVariant = BydSurfaceVariant,
    onSurfaceVariant = BydTextSecondary,
    outline = BydBorder,
    outlineVariant = BydBorderLight,
    error = BydRose,
    onError = BydTextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // We prioritize our sleek BYD theme
    content: @Composable () -> Unit
) {
    val colorScheme = BydDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = BydDarkBg.toArgb()
                window.navigationBarColor = BydDarkBg.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
