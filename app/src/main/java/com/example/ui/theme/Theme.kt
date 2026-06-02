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

private val LuxuryColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = LuxuryBlack,
    primaryContainer = LuxuryCharcoal,
    onPrimaryContainer = LuxuryGoldBright,
    secondary = LuxuryGoldMuted,
    onSecondary = LuxuryWhite,
    background = LuxuryBlack,
    onBackground = LuxuryWhite,
    surface = LuxuryCharcoal,
    onSurface = LuxuryWhite,
    surfaceVariant = LuxuryDarkGrey,
    onSurfaceVariant = LuxuryGrey,
    outline = LuxuryBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark mode by default for luxury presentation
    content: @Composable () -> Unit,
) {
    val colorScheme = LuxuryColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
