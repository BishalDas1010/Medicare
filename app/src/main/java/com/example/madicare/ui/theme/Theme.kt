package com.example.madicare.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkAddColors.primary,
    onPrimary = Color.White,
    primaryContainer = DarkAddColors.tintBg,
    onPrimaryContainer = DarkAddColors.textPrimary,
    secondary = DarkAddColors.tintIcon,
    onSecondary = Color.White,
    background = DarkAddColors.background,
    surface = DarkAddColors.surface,
    onBackground = DarkAddColors.textPrimary,
    onSurface = DarkAddColors.textPrimary,
    error = DarkAddColors.error,
    errorContainer = DarkAddColors.errorBg,
    outline = DarkAddColors.line
)

private val LightColorScheme = lightColorScheme(
    primary = LightAddColors.primary,
    onPrimary = Color.White,
    primaryContainer = LightAddColors.tintBg,
    onPrimaryContainer = LightAddColors.textPrimary,
    secondary = LightAddColors.tintIcon,
    onSecondary = Color.White,
    background = LightAddColors.background,
    surface = LightAddColors.surface,
    onBackground = LightAddColors.textPrimary,
    onSurface = LightAddColors.textPrimary,
    error = LightAddColors.error,
    errorContainer = LightAddColors.errorBg,
    outline = LightAddColors.line
)

@Composable
fun MadicareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Set to false by default to consistently use the app's teal theme across devices
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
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
