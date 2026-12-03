package com.example.ui.theme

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
    primary = MihaiOrange,
    secondary = MihaiOrangeDark,
    tertiary = MihaiOrangeSoft,
    background = MihaiDark,
    surface = MihaiCharcoal,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = MihaiDark,
    onBackground = Color.White,
    onSurface = Color.White,
    outline = MihaiCharcoal
)

private val LightColorScheme = lightColorScheme(
    primary = MihaiDark,
    secondary = MihaiOrange,
    tertiary = MihaiOrangeDark,
    background = MihaiSoft,
    surface = MihaiWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = MihaiDark,
    onSurface = MihaiDark,
    outline = MihaiLine
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve mihai.my signature theme
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
