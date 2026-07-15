package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = EcoMint,
    onPrimary = DarkGrayCanvas,
    primaryContainer = EcoGreenDark,
    onPrimaryContainer = TextLight,
    secondary = EcoMint,
    onSecondary = DarkGrayCanvas,
    background = DarkGrayCanvas,
    onBackground = TextLight,
    surface = DarkGraySurface,
    onSurface = TextLight,
    error = AlertOrange,
    onError = TextLight
)

private val LightColorScheme = lightColorScheme(
    primary = EcoGreenLight,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = EcoSoftGray,
    onPrimaryContainer = EcoGreenDark,
    secondary = EcoGreenLight,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = EcoCream,
    onBackground = TextDark,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = TextDark,
    surfaceVariant = EcoSoftGray,
    onSurfaceVariant = TextDark,
    outlineVariant = EcoSoftGray,
    error = AlertOrange,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Force light theme with bela/blago zuckasta pozadina
    dynamicColor: Boolean = false, // Disabled dynamic colors by default to retain custom eco identity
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
