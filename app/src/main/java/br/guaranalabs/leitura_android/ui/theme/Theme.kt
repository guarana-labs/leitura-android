package br.guaranalabs.leitura_android.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = LightAccent,
    onPrimaryContainer = Ink,
    secondary = LightMutedForeground,
    onSecondary = Paper,
    secondaryContainer = LightMuted,
    onSecondaryContainer = Ink,
    tertiary = LightLink,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = LightMuted,
    onSurfaceVariant = LightMutedForeground,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = LightMuted,
    surfaceContainerHighest = LightAccent,
    outline = LightOutline,
    outlineVariant = LightBorder,
    error = LightDestructive,
    onError = Paper,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkForeground,
    onPrimary = DarkBackground,
    primaryContainer = DarkAccent,
    onPrimaryContainer = DarkForeground,
    secondary = DarkMutedForeground,
    onSecondary = DarkBackground,
    secondaryContainer = DarkMuted,
    onSecondaryContainer = DarkForeground,
    tertiary = DarkLink,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkForeground,
    surface = DarkBackground,
    onSurface = DarkForeground,
    surfaceVariant = DarkMuted,
    onSurfaceVariant = DarkMutedForeground,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkPopover,
    surfaceContainer = Color(0xFF161616),
    surfaceContainerHigh = DarkMuted,
    surfaceContainerHighest = DarkAccent,
    outline = DarkOutline,
    outlineVariant = DarkBorder,
    error = DarkDestructive,
    onError = DarkBackground,
)

@Composable
fun LeituraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default: the neutral palette is part of Leitura's identity (and lets book covers stand out).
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
        shapes = Shapes,
        content = content
    )
}
