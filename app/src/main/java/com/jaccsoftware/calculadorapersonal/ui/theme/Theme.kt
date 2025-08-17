package com.jaccsoftware.calculadorapersonal.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),        // Azul claro para botones numéricos
    secondary = Color(0xFF424242),      // Gris claro para operaciones
    tertiary = Color(0xFF43AA8B),       // Verde para igual
    background = Color(0xFF181A20),     // Fondo general oscuro
    surface = Color(0xFF23272F),        // Cuadros de resultado
    onPrimary = Color.White,            // Texto en botones azules y títulos
    onSecondary = Color.White,          // Texto en botones de operación
    onTertiary = Color.Black,           // Texto en botón igual
    onBackground = Color.White,         // Texto principal
    onSurface = Color.White             // Texto operaciones/resultados
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),        // Azul para botones numéricos
    secondary = Color(0xFF223A5E),      // Azul oscuro para operaciones
    tertiary = Color(0xFF43AA8B),       // Verde para igual
    background = Color(0xFFFFFFFF),     // Fondo general blanco
    surface = Color(0xFFF3F6F9),        // Cuadros de resultado
    onPrimary = Color.White,            // Texto en botones azules
    onSecondary = Color.White,          // Texto en botones de operación
    onTertiary = Color.White,           // Texto en botón igual
    onBackground = Color(0xFF223A5E),   // Texto principal y títulos
    onSurface = Color(0xFF223A5E)       // Texto operaciones/resultados
)



// Colores personalizados para el fondo de resultado y título
data class CalculatorCustomColors(
    val resultBackground: Color,
    val titleColor: Color,
    val historyHighlight: Color
)

@Composable
fun calculatorCustomColors(): CalculatorCustomColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        CalculatorCustomColors(
            resultBackground = Color(0xFF23272F),
            titleColor = Color.White,
            historyHighlight = Color(0xFF223A5E)
        )
    } else {
        CalculatorCustomColors(
            resultBackground = Color(0xFFF3F6F9),
            titleColor = Color.Black,
            historyHighlight = Color(0xFFD6E4FF)
        )
    }
}

@Composable
fun CalculadoraPersonalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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