package com.example.galponseguro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = Color(0xFF00390A),
    primaryContainer = VerdeContenedorOscuro,
    onPrimaryContainer = VerdeContenedor,
    secondary = AmbarClaro,
    onSecondary = Color(0xFF3E2E00),
    tertiary = CafeClaro,
    onTertiary = Color(0xFF2B1712)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeGalpon,
    onPrimary = Color.White,
    primaryContainer = VerdeContenedor,
    onPrimaryContainer = VerdeGalponOscuro,
    secondary = Ambar,
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = AmbarContenedor,
    onSecondaryContainer = Color(0xFF3E2E00),
    tertiary = CafeTierra,
    onTertiary = Color.White,
    background = Crema,
    surface = Crema
)

/** Tema propio de la app (no se usa el color dinámico del sistema para mantener la identidad visual). */
@Composable
fun GalponSeguroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
