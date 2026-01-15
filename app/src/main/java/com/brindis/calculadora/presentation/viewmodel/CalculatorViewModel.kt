package com.brindis.calculadora.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.brindis.calculadora.domain.model.CalculatorAction
import com.brindis.calculadora.domain.model.CalculatorState
import com.brindis.calculadora.domain.usecase.CalculatorOperations

class CalculatorViewModel : ViewModel() {

    var state by mutableStateOf(CalculatorState())
        private set

    fun onAction(action: CalculatorAction) {
        state = CalculatorOperations.processAction(state, action)
    }
}