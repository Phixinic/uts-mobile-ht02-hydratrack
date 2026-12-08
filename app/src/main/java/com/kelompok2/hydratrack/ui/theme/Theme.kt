
package com.kelompok2.hydratrack.ui.theme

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

// LIGHT MODE
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,

    primaryContainer = IconBackground,
    onPrimaryContainer = DeepBlue,

    secondary = SkyBlue,
    onSecondary = DeepBlue,

    secondaryContainer = ChartBackground,
    onSecondaryContainer = PrimaryText,

    tertiary = CyanBlue,
    onTertiary = DeepBlue,

    background = LightBackground,
    onBackground = PrimaryText,

    surface = LightSurface,
    onSurface = PrimaryText,

    surfaceVariant = ChartBackground,
    onSurfaceVariant = Color(0xFF596B8C),

    outline = Color(0xFF8190AE),
    outlineVariant = LightBorder,

    error = ErrorRed,
    onError = Color.White
)

// DARK MODE
private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkBackground,

    primaryContainer = DeepBlue,
    onPrimaryContainer = DarkText,

    secondary = SkyBlue,
    onSecondary = DarkBackground,

    secondaryContainer = DarkSurface,
    onSecondaryContainer = DarkText,

    tertiary = CyanBlue,
    onTertiary = DarkBackground,

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,

    surfaceVariant = DarkBorder,
    onSurfaceVariant = DarkSecondaryText,

    outline = DarkSecondaryText,
    outlineVariant = DarkBorder,

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

// MAIN APPLICATION THEME
@Composable
fun HydraTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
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
