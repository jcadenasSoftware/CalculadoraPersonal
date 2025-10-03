package com.jaccsoftware.calculadorapersonal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import com.jaccsoftware.calculadorapersonal.ui.theme.calculatorCustomColors
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit

// Los colores de los botones y fondos ahora se obtienen del tema y los personalizados, no uses colores fijos aquí.

// Función auxiliar para formatear números de forma robusta e independiente de locale
private fun formatDisplayNumber(number: String): String {
    try {
        if (number.isBlank()) return ""

        // Manejo de signo y porcentaje
        var s = number.trim()
        val isNegative = s.startsWith("-")
        if (isNegative) s = s.removePrefix("-")
        val hasPercent = s.endsWith("%")
        if (hasPercent) s = s.removeSuffix("%")

        // Normalizar separadores: quitar espacios y separadores de miles existentes
        // Detectar separador decimal si sólo hay comas y no hay puntos => usar coma como decimal
        val containsDot = s.contains('.')
        val containsComma = s.contains(',')

        s = if (!containsDot && containsComma) {
            // Tratar la última coma como separador decimal y eliminar el resto de comas como miles
            val lastComma = s.lastIndexOf(',')
            val intPart = s.substring(0, lastComma).replace(",", "")
            val fracPart = s.substring(lastComma + 1)
            "$intPart.$fracPart"
        } else {
            // Quitar todas las comas (posibles separadores de miles) y dejar el punto como decimal
            s.replace(",", "")
        }

        // Sanear: permitir solo dígitos y un único punto decimal
        // Eliminar cualquier carácter no numérico salvo el punto
        s = s.filter { it.isDigit() || it == '.' }
        // Si hubiera múltiples puntos, conservar solo el primero
        val firstDot = s.indexOf('.')
        if (firstDot != -1) {
            val before = s.substring(0, firstDot)
            val after = s.substring(firstDot + 1).replace(".", "")
            s = before + "." + after
        }

        // Si queda algo no numérico (aparte del punto), devolver original para no romper la vista
        if (s.isEmpty() || s == ".") {
            val prefix = if (isNegative) "-" else ""
            val suffix = if (hasPercent) "%" else ""
            return prefix + s + suffix
        }

        // Separar parte entera y decimal usando el punto normalizado
        val parts = s.split('.')
        val wholeRaw = parts[0].ifEmpty { "0" }
        val decimalRaw = if (parts.size > 1) parts[1] else null

        // Formatear miles en la parte entera con comas (estilo US)
        val wholePart = wholeRaw.reversed().chunked(3).joinToString(",").reversed()

        // Mantener los decimales sólo con dígitos para evitar ",," u otros artefactos
        val decimalDigits = decimalRaw?.filter { it.isDigit() }

        var formatted = if (decimalDigits != null && decimalDigits.isNotEmpty()) {
            "$wholePart.$decimalDigits"
        } else {
            wholePart
        }

        // Salvaguardas finales: colapsar comas repetidas y evitar combinaciones ",." o ".,"
        formatted = formatted.replace(Regex(",{2,}"), ",")
            .replace(".,", ".")
            .replace(",.", ".")

        val prefix = if (isNegative) "-" else ""
        val suffix = if (hasPercent) "%" else ""
        return prefix + formatted + suffix
    } catch (e: Exception) {
        return number
    }
}

@Composable
fun Calculator(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = calculatorCustomColors()
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Título con estilo y responsive: ajusta tamaños según ancho de pantalla
            val configuration = LocalConfiguration.current
            val sw = configuration.screenWidthDp
            val isTabletPortrait = configuration.smallestScreenWidthDp >= 600
            val titleSize = when {
                sw < 320 -> 18.sp
                sw < 360 -> 22.sp
                sw < 400 -> 26.sp
                else -> 32.sp
            }
            val titleWeight = if (sw < 360) FontWeight.SemiBold else FontWeight.Bold
            val gap = if (isTabletPortrait) 8.dp else 6.dp

            Text(
                text = buildAnnotatedString {
                    append("Calculadora ")
                    withStyle(style = SpanStyle(fontSize = titleSize, fontWeight = titleWeight)) {
                        append("Personal")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = titleSize,
                fontWeight = titleWeight,
                fontFamily = FontFamily.Default,
                color = customColors.titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            // Área de historial
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (isTabletPortrait) 1.0f else 0.7f)
                    .background(customColors.resultBackground)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 16.dp),
                    reverseLayout = false
                ) {
                    items(state.history.reversed()) { historyItem ->
                        val isRecent = historyItem.id == state.history.lastOrNull()?.id
                        
                        Text(
                            text = "${formatDisplayNumber(historyItem.number1)} ${historyItem.operation?.let { getOperationSymbol(it) }} ${formatDisplayNumber(historyItem.number2)} = ${formatDisplayNumber(historyItem.result)}",
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAction(CalculatorAction.EditHistory(historyItem))
                                }
                                .background(
                                    if (isRecent) customColors.historyHighlight
                                    else Color.Transparent
                                )
                                .padding(vertical = 8.dp, horizontal = 16.dp),
                            fontWeight = if (isRecent) FontWeight.Bold else FontWeight.Light,
                            fontSize = 20.sp,
                            color = customColors.titleColor,
                        )
                    }
                }
            }

            // Área de operación actual
            Text(
                text = buildString {
                    append(state.expression)
                    if (state.operation != null) {
                        if (state.expression.isNotEmpty()) {
                            append(" ")
                        }
                        append(getOperationSymbol(state.operation))
                        if (state.number2.isNotEmpty()) {
                            append(" ")
                            append(state.number2)
                        }
                    }
                },
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(customColors.resultBackground)
                    .padding(vertical = 16.dp, horizontal = 16.dp),
                fontWeight = FontWeight.Light,
                fontSize = if (isTabletPortrait) 28.sp else 24.sp,
                color = customColors.titleColor,
                maxLines = 1
            )
            
            // Área de resultado
            Text(
                text = formatDisplayNumber(state.currentResult.ifEmpty {
                    when {
                        state.operation == null -> state.number1
                        state.number2.isEmpty() -> state.number1
                        else -> state.number2
                    }
                }),
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(customColors.resultBackground)
                    .padding(vertical = 16.dp, horizontal = 16.dp),
                fontWeight = FontWeight.Normal,
                fontSize = if (isTabletPortrait) 64.sp else 60.sp,
                color = customColors.titleColor,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(gap))

            // Definir altura de filas y tamaños de botón para dejar más espacio a los displays en todos los dispositivos
            val rowHeight = if (isTabletPortrait) 88.dp else 68.dp
            val buttonBase = Modifier.fillMaxHeight()
            val buttonTextSize: TextUnit = if (isTabletPortrait) 24.sp else 26.sp

            // Primera fila
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (rowHeight != Dp.Unspecified) Modifier.height(rowHeight) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalculatorButton(
                    symbol = "C",
                    modifier = Modifier
                        .background(Color(0xFFE53935))
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Clear)
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "√",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.SquareRoot))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "%",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Percentage)
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "÷",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Divide))
                    },
                    textSize = buttonTextSize
                )
            }
            
            // Las filas de números mantienen la misma estructura pero con los nuevos colores
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (rowHeight != Dp.Unspecified) Modifier.height(rowHeight) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalculatorButton(
                    symbol = "7",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(7))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "8",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(8))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "9",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(9))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "×",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Multiply))
                    },
                    textSize = buttonTextSize
                )
            }
            
            // Fila de números 4-6 y resta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (rowHeight != Dp.Unspecified) Modifier.height(rowHeight) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalculatorButton(
                    symbol = "4",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(4))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "5",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(5))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "6",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(6))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "-",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Subtract))
                    },
                    textSize = buttonTextSize
                )
            }
            
            // Fila de números 1-3 y suma
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (rowHeight != Dp.Unspecified) Modifier.height(rowHeight) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalculatorButton(
                    symbol = "1",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(1))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "2",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(2))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "3",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(3))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "+",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Add))
                    },
                    textSize = buttonTextSize
                )
            }
            
            // Última fila con 0, punto decimal, borrar y igual
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (rowHeight != Dp.Unspecified) Modifier.height(rowHeight) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalculatorButton(
                    symbol = "0",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(0))
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = ".",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Decimal)
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "⌫",
                    modifier = Modifier
                        .background(Color(0xFFE53935))
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Delete)
                    },
                    textSize = buttonTextSize
                )
                CalculatorButton(
                    symbol = "=",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary)
                        .then(buttonBase)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Calculate)
                    },
                    textSize = buttonTextSize
                )
            }
            
            // Texto de crédito
            Text(
                text = "Elaborado por: Ing. Joel Cadenas",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    textSize: TextUnit = 32.sp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .then(modifier)
            .padding(2.dp)
    ) {
        Text(
            text = symbol,
            fontSize = textSize,
            color = Color.White
        )
    }
} 