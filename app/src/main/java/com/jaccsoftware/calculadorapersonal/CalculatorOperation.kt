package com.jaccsoftware.calculadorapersonal

sealed class CalculatorOperation {
    object Add : CalculatorOperation()
    object Subtract : CalculatorOperation()
    object Multiply : CalculatorOperation()
    object Divide : CalculatorOperation()
    object Percentage : CalculatorOperation()
    object SquareRoot : CalculatorOperation()
}

data class HistoryItem(
    val id: Long,
    val number1: String,
    val operation: CalculatorOperation?,
    val number2: String,
    val result: String
)

data class CalculatorState(
    val number1: String = "",
    val number2: String = "",
    val operation: CalculatorOperation? = null,
    val expression: String = "",
    val currentResult: String = "",
    val history: List<HistoryItem> = listOf(),
    val editingHistoryId: Long? = null
)

// Movemos la función aquí para que sea accesible desde cualquier parte
fun getOperationSymbol(operation: CalculatorOperation): String {
    return when(operation) {
        is CalculatorOperation.Add -> "+"
        is CalculatorOperation.Subtract -> "-"
        is CalculatorOperation.Multiply -> "×"
        is CalculatorOperation.Divide -> "÷"
        is CalculatorOperation.Percentage -> "%"
        is CalculatorOperation.SquareRoot -> "√"
    }
} 