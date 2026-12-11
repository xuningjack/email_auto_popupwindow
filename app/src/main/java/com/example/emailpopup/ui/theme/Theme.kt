package com.example.emailpopup.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Ink = Color(0xFF14315C)
private val MailBlue = Color(0xFF1B4F8A)
private val Mist = Color(0xFFF3F6FB)
private val Card = Color(0xFFFFFFFF)

private val LightColors = lightColorScheme(
    primary = MailBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4F7),
    onPrimaryContainer = Color(0xFF0B2748),
    secondary = Color(0xFF3E5C78),
    background = Mist,
    onBackground = Color(0xFF1A2332),
    surface = Card,
    onSurface = Color(0xFF1A2332),
    surfaceVariant = Color(0xFFE6EDF6),
    outline = Color(0xFFC5D0DE),
    outlineVariant = Color(0xFFD9E2EE),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DC4F5),
    onPrimary = Ink,
    primaryContainer = Color(0xFF1B3F6E),
    onPrimaryContainer = Color(0xFFD6E4F7),
    secondary = Color(0xFFB7C8DA),
    background = Color(0xFF10151C),
    onBackground = Color(0xFFE7EEF7),
    surface = Color(0xFF1A2330),
    onSurface = Color(0xFFE7EEF7),
    surfaceVariant = Color(0xFF243140),
    outline = Color(0xFF3C4C60),
    outlineVariant = Color(0xFF2C3B4E),
)

@Composable
fun EmailPopupTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalView.current.context
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        DarkColors
    } else {
        LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

private fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
