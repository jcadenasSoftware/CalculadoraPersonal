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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Los colores de los botones y fondos ahora se obtienen del tema y los personalizados, no uses colores fijos aquí.

// Función auxiliar para formatear números con comas
private fun formatDisplayNumber(number: String): String {
    return try {
        val parts = number.split(".")
        val wholePart = parts[0].reversed().chunked(3).joinToString(",").reversed()
        if (parts.size > 1) {
            "$wholePart.${parts[1]}"
        } else {
            wholePart
        }
    } catch (e: Exception) {
        number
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
            // Título "Calculadora"
            Text(
                text = "Jacc Calculadora",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Default,
                color = customColors.titleColor
            )
            
            // Área de historial
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.5f)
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
                            text = "${historyItem.number1} ${historyItem.operation?.let { getOperationSymbol(it) }} ${historyItem.number2} = ${historyItem.result}",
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
                fontSize = 24.sp,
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
                fontSize = 48.sp,
                color = customColors.titleColor,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Primera fila
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton(
                    symbol = "C",
                    modifier = Modifier
                        .background(Color(0xFFE53935))
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Clear)
                    }
                )
                CalculatorButton(
                    symbol = "√",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.SquareRoot))
                    }
                )
                CalculatorButton(
                    symbol = "%",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Percentage)
                    }
                )
                CalculatorButton(
                    symbol = "÷",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Divide))
                    }
                )
            }
            
            // Las filas de números mantienen la misma estructura pero con los nuevos colores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton(
                    symbol = "7",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(7))
                    }
                )
                CalculatorButton(
                    symbol = "8",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(8))
                    }
                )
                CalculatorButton(
                    symbol = "9",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(9))
                    }
                )
                CalculatorButton(
                    symbol = "×",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Multiply))
                    }
                )
            }
            
            // Fila de números 4-6 y resta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton(
                    symbol = "4",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(4))
                    }
                )
                CalculatorButton(
                    symbol = "5",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(5))
                    }
                )
                CalculatorButton(
                    symbol = "6",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(6))
                    }
                )
                CalculatorButton(
                    symbol = "-",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Subtract))
                    }
                )
            }
            
            // Fila de números 1-3 y suma
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton(
                    symbol = "1",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(1))
                    }
                )
                CalculatorButton(
                    symbol = "2",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(2))
                    }
                )
                CalculatorButton(
                    symbol = "3",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(3))
                    }
                )
                CalculatorButton(
                    symbol = "+",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Operation(CalculatorOperation.Add))
                    }
                )
            }
            
            // Última fila con 0, punto decimal, borrar y igual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton(
                    symbol = "0",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Number(0))
                    }
                )
                CalculatorButton(
                    symbol = ".",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Decimal)
                    }
                )
                CalculatorButton(
                    symbol = "⌫",
                    modifier = Modifier
                        .background(Color(0xFFE53935))
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Delete)
                    }
                )
                CalculatorButton(
                    symbol = "=",
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary)
                        .aspectRatio(1f)
                        .weight(1f),
                    onClick = {
                        onAction(CalculatorAction.Calculate)
                    }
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
    onClick: () -> Unit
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
            fontSize = 32.sp,
            color = Color.White
        )
    }
} 