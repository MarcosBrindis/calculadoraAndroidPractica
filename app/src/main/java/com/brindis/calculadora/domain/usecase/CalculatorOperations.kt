package com.brindis.calculadora.domain.usecase

import com.brindis.calculadora.domain.model.CalculatorAction
import com.brindis.calculadora.domain.model.CalculatorOperation
import com.brindis.calculadora.domain.model.CalculatorState

object CalculatorOperations {

    fun processAction(state: CalculatorState, action: CalculatorAction): CalculatorState {
        return when (action) {
            is CalculatorAction.Number -> enterNumber(state, action.number)
            is CalculatorAction.Operation -> enterOperation(state, action.operation)
            is CalculatorAction.Clear -> CalculatorState()
            is CalculatorAction.Delete -> performDeletion(state)
            is CalculatorAction.Decimal -> enterDecimal(state)
            is CalculatorAction.Calculate -> performCalculation(state)
        }
    }

    private fun enterNumber(state: CalculatorState, number: Int): CalculatorState {
        if (state.operation == null) {
            // Estamos ingresando el primer número
            if (state.number1.length >= MAX_NUM_LENGTH) {
                return state
            }
            return state.copy(number1 = state.number1 + number)
        }
        // Estamos ingresando el segundo número
        if (state.number2.length >= MAX_NUM_LENGTH) {
            return state
        }
        return state.copy(number2 = state.number2 + number)
    }

    private fun enterOperation(state: CalculatorState, operation: CalculatorOperation): CalculatorState {
        if (state.number1.isBlank()) {
            return state
        }

        // Si ya hay una operación y un segundo número, calcular primero
        if (state.number2.isNotBlank()) {
            val result = performCalculation(state)
            return result.copy(operation = operation)
        }

        return state.copy(operation = operation)
    }

    private fun performDeletion(state: CalculatorState): CalculatorState {
        return when {
            state.number2.isNotBlank() -> state.copy(number2 = state.number2.dropLast(1))
            state.operation != null -> state.copy(operation = null)
            state.number1.isNotBlank() -> state.copy(number1 = state.number1.dropLast(1))
            else -> state
        }
    }

    private fun enterDecimal(state: CalculatorState): CalculatorState {
        if (state.operation == null) {
            // Decimal en el primer número
            if (state.number1.contains(".") || state.number1.isBlank()) {
                return state
            }
            return state.copy(number1 = state.number1 + ".")
        }

        // Decimal en el segundo número
        if (state.number2.contains(".") || state.number2.isBlank()) {
            return state
        }
        return state.copy(number2 = state.number2 + ".")
    }

    private fun performCalculation(state: CalculatorState): CalculatorState {
        val number1 = state.number1.toDoubleOrNull()
        val number2 = state.number2.toDoubleOrNull()

        if (number1 == null || number2 == null || state.operation == null) {
            return state
        }

        val result = when (state.operation) {
            CalculatorOperation.Add -> number1 + number2
            CalculatorOperation.Subtract -> number1 - number2
            CalculatorOperation.Multiply -> number1 * number2
            CalculatorOperation.Divide -> {
                if (number2 == 0.0) {
                    return state.copy(
                        number1 = "Error",
                        number2 = "",
                        operation = null
                    )
                }
                number1 / number2
            }
        }

        return CalculatorState(
            number1 = formatResult(result),
            number2 = "",
            operation = null
        )
    }

    private fun formatResult(result: Double): String {
        // Si el resultado es un número entero, no mostrar decimales
        return if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            // Limitar a 8 decimales y eliminar ceros innecesarios
            result.toString().take(15)
        }
    }

    private const val MAX_NUM_LENGTH = 10
}