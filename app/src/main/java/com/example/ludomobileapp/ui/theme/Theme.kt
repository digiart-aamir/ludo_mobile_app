package com.example.ludomobileapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

/**
 * One fixed "royal table" scheme in light and dark system modes alike:
 * the felt, walnut and brass are the game's identity, not a theme that
 * flips with the phone setting. Material is only the plumbing underneath
 * (text fields, dialog scrim); the visible surfaces are all custom drawn.
 */
private val RoyalTableColorScheme = darkColorScheme(
    primary = Brass,
    onPrimary = Ink,
    secondary = LudoRed,
    onSecondary = Ivory,
    tertiary = LudoGreen,
    onTertiary = Ivory,
    background = FeltEdge,
    onBackground = Ivory,
    surface = FeltBase,
    onSurface = Ivory,
    surfaceVariant = Cream,
    onSurfaceVariant = Ink,
    outline = BrassDark
)

@Composable
fun LudoMobileAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = FeltEdge.toArgb()
                window.navigationBarColor = FeltEdge.toArgb()
            }
        }
    }

    MaterialTheme(
        colorScheme = RoyalTableColorScheme,
        typography = Typography,
        content = content
    )
}
