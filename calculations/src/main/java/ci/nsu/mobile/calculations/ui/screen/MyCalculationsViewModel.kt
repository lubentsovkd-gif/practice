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

/**
 * ViewModel для экрана списка расчётов пользователя.
 * Отвечает за загрузку, обновление и удаление расчётов.
 */
class MyCalculationsViewModel(
    private val calculationsProvider: CalculationsProvider,
    private val authManager: AuthManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCalculationsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadCalculations()
    }

    /**
     * Загружает расчёты текущего пользователя
     */
    fun loadCalculations() {
        val userId = authManager.getCurrentUserId()
        if (userId == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Пользователь не авторизован"
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                calculationsProvider.getCalculationsForUser(userId).collect { calculations ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            calculations = calculations,
                            isEmpty = calculations.isEmpty()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ошибка загрузки: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Удаляет расчёт по ID
     * @param calculationId ID удаляемого расчёта
     * @param onSuccess колбэк при успешном удалении
     */
    fun deleteCalculation(calculationId: Long, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                calculationsProvider.deleteCalculation(calculationId)
                _uiState.update {
                    it.copy(
                        calculations = it.calculations.filter { calc -> calc.id != calculationId },
                        isEmpty = it.calculations.size <= 1
                    )
                }
                onSuccess?.invoke()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Ошибка удаления: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Обновляет список расчётов (pull-to-refresh)
     */
    fun refresh() {
        loadCalculations()
    }

    /**
     * Очищает сообщение об ошибке
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Сортирует расчёты по указанному критерию
     * @param sortBy критерий сортировки
     */
    fun sortCalculations(sortBy: SortCriteria) {
        val sorted = when (sortBy) {
            SortCriteria.DATE_DESC -> _uiState.value.calculations.sortedByDescending { it.calculationDate }
            SortCriteria.DATE_ASC -> _uiState.value.calculations.sortedBy { it.calculationDate }
            SortCriteria.AMOUNT_DESC -> _uiState.value.calculations.sortedByDescending { it.initialAmount }
            SortCriteria.AMOUNT_ASC -> _uiState.value.calculations.sortedBy { it.initialAmount }
            SortCriteria.FINAL_AMOUNT_DESC -> _uiState.value.calculations.sortedByDescending { it.finalAmount }
            SortCriteria.FINAL_AMOUNT_ASC -> _uiState.value.calculations.sortedBy { it.finalAmount }
        }
        _uiState.update { it.copy(calculations = sorted, currentSort = sortBy) }
    }
}

/**
 * Состояние UI для экрана списка расчётов
 */
data class MyCalculationsUiState(
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val calculations: List<DepositCalculation> = emptyList(),
    val errorMessage: String? = null,
    val currentSort: SortCriteria = SortCriteria.DATE_DESC
)

/**
 * Критерии сортировки списка расчётов
 */
enum class SortCriteria(val displayName: String) {
    DATE_DESC("Новые сначала"),
    DATE_ASC("Старые сначала"),
    AMOUNT_DESC("Сумма (по убыванию)"),
    AMOUNT_ASC("Сумма (по возрастанию)"),
    FINAL_AMOUNT_DESC("Итог (по убыванию)"),
    FINAL_AMOUNT_ASC("Итог (по возрастанию)")
}