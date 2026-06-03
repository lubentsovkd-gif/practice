package ci.nsu.mobile.calculations.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.mobile.domain.interfaces.AuthManager
import ci.nsu.mobile.domain.interfaces.CalculationsProvider
import ci.nsu.mobile.domain.models.DepositCalculation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewCalculationViewModel(
    private val calculationsProvider: CalculationsProvider,
    private val authManager: AuthManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewCalculationUiState())
    val uiState = _uiState.asStateFlow()

    fun updateInitialAmount(value: String) {
        _uiState.update { it.copy(initialAmount = value) }
    }

    fun updatePeriodMonths(value: String) {
        _uiState.update { it.copy(periodMonths = value) }
    }

    fun updateMonthlyTopUp(value: String) {
        _uiState.update { it.copy(monthlyTopUp = value) }
    }

    fun goToStep2() {
        val amount = _uiState.value.initialAmount.toDoubleOrNull()
        val months = _uiState.value.periodMonths.toIntOrNull()

        // Валидация
        val error = DepositCalculator.validateInputs(amount, months)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        // Переход ко второму шагу
        _uiState.update {
            it.copy(
                step = 2,
                initialAmountValue = amount!!,
                periodMonthsValue = months!!,
                errorMessage = null,
                // Определяем процентную ставку на основе срока
                interestRate = DepositCalculator.getInterestRate(months)
            )
        }
    }

    fun goToStep1() {
        _uiState.update {
            it.copy(
                step = 1,
                calculationResult = null,
                errorMessage = null
            )
        }
    }

    fun calculate() {
        val userId = authManager.getCurrentUserId()
        if (userId == null) {
            _uiState.update { it.copy(errorMessage = "Пользователь не авторизован") }
            return
        }

        val amount = _uiState.value.initialAmountValue
        val months = _uiState.value.periodMonthsValue
        val rate = _uiState.value.interestRate
        val topUp = _uiState.value.monthlyTopUp.toDoubleOrNull()

        val calculation = DepositCalculator.calculate(
            userId = userId,
            initialAmount = amount,
            periodMonths = months,
            interestRate = rate,
            monthlyTopUp = topUp
        )

        _uiState.update {
            it.copy(
                step = 3,
                calculationResult = calculation,
                isSaved = false
            )
        }
    }

    fun saveCalculation(onSuccess: () -> Unit) {
        val calculation = _uiState.value.calculationResult
        if (calculation == null) {
            _uiState.update { it.copy(errorMessage = "Нет рассчитанного вклада для сохранения") }
            return
        }

        viewModelScope.launch {
            try {
                calculationsProvider.saveCalculation(calculation)
                _uiState.update { it.copy(isSaved = true) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Ошибка сохранения: ${e.message}") }
            }
        }
    }

    fun reset() {
        _uiState.update { NewCalculationUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

data class NewCalculationUiState(
    // Текущий шаг (1, 2 или 3)
    val step: Int = 1,

    // Поля ввода (строковые для привязки к UI)
    val initialAmount: String = "",
    val periodMonths: String = "",
    val monthlyTopUp: String = "",

    // Распарсенные значения (для расчётов)
    val initialAmountValue: Double = 0.0,
    val periodMonthsValue: Int = 0,
    val interestRate: Double = 0.0,

    // Результат расчёта
    val calculationResult: DepositCalculation? = null,

    // Состояние сохранения
    val isSaved: Boolean = false,

    // Ошибки
    val errorMessage: String? = null
)