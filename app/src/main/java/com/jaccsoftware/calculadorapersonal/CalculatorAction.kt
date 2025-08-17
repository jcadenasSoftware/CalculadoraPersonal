package com.jaccsoftware.calculadorapersonal

sealed class CalculatorAction {
    data class Number(val number: Int): CalculatorAction()
    data class Operation(val operation: CalculatorOperation): CalculatorAction()
    data class SelectHistory(val historyItem: HistoryItem): CalculatorAction()
    data class EditHistory(val historyItem: HistoryItem): CalculatorAction()
    object Clear: CalculatorAction()
    object Delete: CalculatorAction()
    object Calculate: CalculatorAction()
    object Decimal: CalculatorAction()
    object Percentage: CalculatorAction()
} 