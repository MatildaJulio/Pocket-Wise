package com.example.myapplication.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DarkNavy,
    primaryContainer = OceanBlue,
    onPrimaryContainer = SkyBlue,
    secondary = SkyBlue,
    onSecondary = DarkNavy,
    secondaryContainer = SteelBlue,
    onSecondaryContainer = ElectricCyan,
    tertiary = SteelBlue,
    onTertiary = DarkNavy,
    background = DarkNavy,
    onBackground = SkyBlue,
    surface = OceanBlue,
    onSurface = ElectricCyan,
    error = ElectricCyan,
    onError = DarkNavy
)

private val LightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = SkyBlue,
    primaryContainer = SkyBlue,
    onPrimaryContainer = DarkNavy,
    secondary = SteelBlue,
    onSecondary = DarkNavy,
    secondaryContainer = ElectricCyan,
    onSecondaryContainer = DarkNavy,
    tertiary = ElectricCyan,
    onTertiary = DarkNavy,
    background = SkyBlue,
    onBackground = DarkNavy,
    surface = SteelBlue,
    onSurface = DarkNavy,
    error = DarkNavy,
    onError = SkyBlue
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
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
