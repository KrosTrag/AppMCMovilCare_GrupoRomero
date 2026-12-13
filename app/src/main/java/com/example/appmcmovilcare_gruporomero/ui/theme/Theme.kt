package com.example.appmcmovilcare_gruporomero.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FC7FF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF174A73),
    onPrimaryContainer = Color(0xFFD3E8FF),
    secondary = Color(0xFF7BD4D0),
    onSecondary = Color(0xFF003735),
    secondaryContainer = Color(0xFF14504E),
    onSecondaryContainer = Color(0xFFB7F0EC),
    tertiary = Color(0xFFFFC078),
    onTertiary = Color(0xFF482900),
    tertiaryContainer = Color(0xFF654000),
    onTertiaryContainer = Color(0xFFFFDDB5),
    background = Color(0xFF0D1723),
    onBackground = Color(0xFFE1EAF4),
    surface = Color(0xFF111F2D),
    onSurface = Color(0xFFE1EAF4),
    surfaceVariant = Color(0xFF27394B),
    onSurfaceVariant = Color(0xFFB9C9D9),
    outline = Color(0xFF899BAE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF155FA0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E9FF),
    onPrimaryContainer = Color(0xFF082D50),
    secondary = Color(0xFF087A78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9EFEC),
    onSecondaryContainer = Color(0xFF003735),
    tertiary = Color(0xFF765900),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE9AE),
    onTertiaryContainer = Color(0xFF251A00),
    background = Color(0xFFF3F7FB),
    onBackground = Color(0xFF172B3F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF172B3F),
    surfaceVariant = Color(0xFFE5EDF5),
    onSurfaceVariant = Color(0xFF465C72),
    outline = Color(0xFF71869B),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun AppMCmovilCare_GrupoRomeroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}