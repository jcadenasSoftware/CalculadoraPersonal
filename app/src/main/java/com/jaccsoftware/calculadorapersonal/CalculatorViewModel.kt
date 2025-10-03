package com.jaccsoftware.calculadorapersonal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State
import androidx.compose.runtime.MutableState
import java.util.Locale

class CalculatorViewModel : ViewModel() {
    private val _state = mutableStateOf(CalculatorState())
    val state: State<CalculatorState> = _state

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.SelectHistory -> {
                // Carga el resultado en number1 para continuar operando
                _state.value = _state.value.copy(
                    number1 = action.historyItem.result,
                    number2 = "",
                    operation = null,
                    expression = ""
                )
            }
            is CalculatorAction.EditHistory -> {
                _state.value = _state.value.copy(
                    number1 = action.historyItem.number1,
                    number2 = action.historyItem.number2,
                    operation = action.historyItem.operation,
                    expression = action.historyItem.number1,
                    currentResult = "",
                    editingHistoryId = action.historyItem.id
                )
            }
            is CalculatorAction.Number -> enterNumber(action.number)
            is CalculatorAction.Operation -> enterOperation(action.operation)
            is CalculatorAction.Calculate -> {
                if (_state.value.editingHistoryId != null) {
                    val historyItem = HistoryItem(
                        id = System.currentTimeMillis(),
                        number1 = _state.value.number1,
                        operation = _state.value.operation,
                        number2 = _state.value.number2,
                        result = ""
                    )
                    recalculateHistory(historyItem)
                } else {
                    calculate()
                }
            }
            is CalculatorAction.Clear -> _state.value = CalculatorState()
            is CalculatorAction.Decimal -> enterDecimal()
            is CalculatorAction.Delete -> delete()
            is CalculatorAction.Percentage -> enterPercentage()
        }
    }

    private fun delete() {
        val currentState = _state.value
        when {
            currentState.number2.isNotEmpty() -> _state.value = currentState.copy(number2 = currentState.number2.dropLast(1))
            currentState.operation != null -> _state.value = currentState.copy(operation = null)
            currentState.number1.isNotEmpty() -> _state.value = currentState.copy(number1 = currentState.number1.dropLast(1))
        }
    }

    private fun enterDecimal() {
        val currentState = _state.value
        if (currentState.operation == null && !currentState.number1.contains(".") && currentState.number1.isNotEmpty()) {
            _state.value = currentState.copy(number1 = currentState.number1 + ".")
            return
        }
        if (!currentState.number2.contains(".") && currentState.number2.isNotEmpty()) {
            _state.value = currentState.copy(number2 = currentState.number2 + ".")
        }
    }

    private fun formatNumber(number: String): String {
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

    private fun calculate() {
        val number1Raw = state.value.number1
        val number2Raw = state.value.number2
        val hasOperation = state.value.operation != null

        // Si solo hay un número y termina en %, dividir entre 100
        if (!hasOperation && number1Raw.endsWith("%")) {
            val number1 = number1Raw.replace("%", "").toDoubleOrNull()
            val result = if (number1 != null) number1 / 100.0 else return

            val formattedResult = if (result % 1.0 == 0.0) {
                result.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", result)
            }

            val historyItem = HistoryItem(
                id = System.currentTimeMillis(),
                number1 = state.value.number1,
                operation = null,
                number2 = "",
                result = formattedResult
            )

            _state.value = state.value.copy(
                number1 = formattedResult,
                number2 = "",
                operation = null,
                expression = "",
                currentResult = formattedResult,
                history = state.value.history + historyItem,
                editingHistoryId = null
            )
            return
        }

        val number1 = number1Raw.replace("%", "").toDoubleOrNull()
        val number2 = number2Raw.replace("%", "").toDoubleOrNull()

        if (number1 != null) {
            val result = when (state.value.operation) {
                is CalculatorOperation.Add -> {
                    if (number2Raw.endsWith("%")) {
                        val percentage = number1 * (number2!! / 100.0)
                        number1 + percentage
                    } else {
                        number1 + (number2 ?: 0.0)
                    }
                }
                is CalculatorOperation.Subtract -> {
                    if (number2Raw.endsWith("%")) {
                        val percentage = number1 * (number2!! / 100.0)
                        number1 - percentage
                    } else {
                        number1 - (number2 ?: 0.0)
                    }
                }
                is CalculatorOperation.Multiply -> {
                    if (number2Raw.endsWith("%")) {
                        number1 * (number2!! / 100.0)
                    } else {
                        number1 * (number2 ?: 0.0)
                    }
                }
                is CalculatorOperation.Divide -> {
                    if (number2Raw.endsWith("%")) {
                        val divisor = number2!! / 100.0
                        if (divisor != 0.0) number1 / divisor else 0.0
                    } else {
                        if (number2 != 0.0) number1 / number2!! else 0.0
                    }
                }
                is CalculatorOperation.SquareRoot -> Math.sqrt(number1)
                else -> return
            }

            val formattedResult = if (result % 1.0 == 0.0) {
                result.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", result)
            }

            val historyItem = HistoryItem(
                id = System.currentTimeMillis(),
                number1 = state.value.number1,
                operation = state.value.operation,
                number2 = state.value.number2,
                result = formattedResult
            )

            if (state.value.editingHistoryId != null) {
                val editedIndex = state.value.history.indexOfFirst { it.id == state.value.editingHistoryId }
                if (editedIndex != -1) {
                    recalculateHistory(historyItem)
                    return
                }
            }

            _state.value = state.value.copy(
                number1 = formattedResult,
                number2 = "",
                operation = null,
                expression = "",
                currentResult = formattedResult,
                history = state.value.history + historyItem,
                editingHistoryId = null
            )
        }
    }

    private fun calculateSquareRoot() {
        val number = state.value.number1.toDoubleOrNull()
        if (number != null && number >= 0) {
            calculate()
        }
    }

    private fun enterOperation(operation: CalculatorOperation) {
        if (state.value.number1.isNotEmpty()) {
            if (state.value.operation != null && state.value.number2.isNotEmpty()) {
                calculate()
            }
            _state.value = state.value.copy(
                operation = operation,
                expression = if (state.value.expression.isEmpty()) state.value.number1 else state.value.expression
            )
        }
    }

    private fun enterNumber(number: Int) {
        if (state.value.operation == null) {
            if (state.value.number1.length >= MAX_NUM_LENGTH) {
                return
            }
            _state.value = state.value.copy(number1 = state.value.number1 + number)
            return
        }
        if (state.value.number2.length >= MAX_NUM_LENGTH) {
            return
        }
        _state.value = state.value.copy(number2 = state.value.number2 + number)
    }

    private fun enterPercentage() {
        val currentState = state.value
        if (currentState.operation == null && currentState.number1.isNotEmpty() && !currentState.number1.endsWith("%")) {
            _state.value = currentState.copy(number1 = currentState.number1 + "%")
        } else if (currentState.operation != null && currentState.number2.isNotEmpty() && !currentState.number2.endsWith("%")) {
            _state.value = currentState.copy(number2 = currentState.number2 + "%")
        }
    }

    private fun recalculateHistory(editedItem: HistoryItem) {
        // Encontramos el índice del item editado
        val editedIndex = state.value.history.indexOfFirst { it.id == state.value.editingHistoryId }
        if (editedIndex == -1) return

        val newHistory = mutableListOf<HistoryItem>()
        var runningResult = 0.0

        // Mantenemos todos los items anteriores al editado sin cambios
        for (i in 0 until editedIndex) {
            newHistory.add(state.value.history[i])
            runningResult = state.value.history[i].result.toDoubleOrNull() ?: 0.0
        }

        // Calculamos el resultado del item editado
        val editedNumber1 = if (editedIndex == 0) state.value.number1.toDoubleOrNull() ?: 0.0
                           else runningResult
        val editedNumber2 = state.value.number2.replace("%", "").toDoubleOrNull() ?: 0.0

        runningResult = when (state.value.operation) {
            is CalculatorOperation.Add -> {
                if (state.value.number2.endsWith("%")) {
                    val percentage = editedNumber1 * (editedNumber2 / 100.0)
                    editedNumber1 + percentage
                } else {
                    editedNumber1 + editedNumber2
                }
            }
            is CalculatorOperation.Subtract -> {
                if (state.value.number2.endsWith("%")) {
                    val percentage = editedNumber1 * (editedNumber2 / 100.0)
                    editedNumber1 - percentage
                } else {
                    editedNumber1 - editedNumber2
                }
            }
            is CalculatorOperation.Multiply -> editedNumber1 * editedNumber2
            is CalculatorOperation.Divide -> {
                if (editedNumber2 != 0.0) editedNumber1 / editedNumber2 else editedNumber1
            }
            is CalculatorOperation.SquareRoot -> Math.sqrt(editedNumber1)
            else -> editedNumber1
        }

        val formattedResult = if (runningResult % 1.0 == 0.0) {
            runningResult.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", runningResult)
        }

        // Agregamos el item editado con el nuevo resultado
        newHistory.add(HistoryItem(
            id = editedItem.id,
            number1 = state.value.number1,
            operation = state.value.operation,
            number2 = state.value.number2,
            result = formattedResult
        ))

        // Recalculamos los items posteriores al editado
        for (i in editedIndex + 1 until state.value.history.size) {
            val currentItem = state.value.history[i]
            val num2 = currentItem.number2.replace("%", "").toDoubleOrNull() ?: 0.0

            runningResult = when (currentItem.operation) {
                is CalculatorOperation.Add -> runningResult + num2
                is CalculatorOperation.Subtract -> runningResult - num2
                is CalculatorOperation.Multiply -> runningResult * num2
                is CalculatorOperation.Divide -> if (num2 != 0.0) runningResult / num2 else runningResult
                is CalculatorOperation.SquareRoot -> Math.sqrt(runningResult)
                else -> runningResult
            }

            val newResult = if (runningResult % 1.0 == 0.0) {
                runningResult.toInt().toString()
            } else {
                String.format(Locale.US, "%.2f", runningResult)
            }

            newHistory.add(currentItem.copy(result = newResult))
        }

        // Actualizamos el estado
        _state.value = state.value.copy(
            history = newHistory,
            number1 = runningResult.toString(),
            number2 = "",
            operation = null,
            expression = "",
            editingHistoryId = null,
            currentResult = runningResult.toString()
        )
    }

    companion object {
        private const val MAX_NUM_LENGTH = 10
    }
} 