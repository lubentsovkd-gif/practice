package ci.nsu.mobile.auth.ui.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.mobile.auth.data.repository.AuthRepository
import ci.nsu.mobile.domain.utils.Result  // ← из :domain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository,
    private val onLoginSuccess: (Long) -> Unit  // ← колбэк, передаём userId
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun login(login: String, password: String) {  // ← убрали onSuccess из параметров
        if (login.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Введите логин")
            return
        }
        if (password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Введите пароль")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.login(login, password)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    val userId = repository.getCurrentUserId()
                    if (userId != null) {
                        onLoginSuccess(userId)  // ← вызываем колбэк
                    }
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.message ?: "Ошибка входа"
                    )
                }
            }
        }
    }
}

data class LoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)