package com.callagent.gateway.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    background = Background,
    surface = BackgroundElevated,
    primary = Primary,
    primaryContainer = PrimaryDark,
    onPrimary = Color.White,
    secondary = Secondary,
    secondaryContainer = SecondaryDark,
    onSecondary = Color.White,
    tertiary = AccentPink,
    error = Error,
    onError = Color.White,
    outline = Border,
    outlineVariant = BorderFocus
)

private val LightColorScheme = lightColorScheme(
    background = Color(0xFFF9FAFB),
    surface = Color.White,
    primary = Primary,
    primaryContainer = PrimaryLight,
    onPrimary = Color.White,
    secondary = Secondary,
    secondaryContainer = SecondaryLight,
    onSecondary = Color.White,
    tertiary = AccentPink,
    error = Error,
    onError = Color.White,
    outline = Border,
    outlineVariant = Primary
)

@Composable
fun AgentCallTheme(
    darkTheme: Boolean = true, // Always dark by default - Linear style
    dynamicColor: Boolean = false, // No dynamic colors - use our custom palette
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(android.app.Application()) else dynamicLightColorScheme(android.app.Application())
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
