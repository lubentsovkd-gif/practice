package ci.nsu.mobile.auth.ui.screen.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ci.nsu.mobile.auth.data.repository.AuthRepository
import ci.nsu.mobile.domain.models.GroupDto
import ci.nsu.mobile.domain.models.PersonDto
import ci.nsu.mobile.domain.models.RegisterRequest
import ci.nsu.mobile.domain.utils.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val repository: AuthRepository,
    private val onRegisterSuccess: () -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            when (val result = repository.getGroups()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(groups = result.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = "Ошибка загрузки групп"
                    )
                }
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        middleName: String?,
        birthDate: String,
        gender: String,
        groupId: Int,
        login: String,
        password: String,
        email: String,
        phoneNumber: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val person = PersonDto(
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                birthDate = birthDate,
                gender = gender,
                groupId = groupId
            )

            val request = RegisterRequest(
                login = login,
                password = password,
                email = email,
                phoneNumber = phoneNumber,
                person = person
            )

            when (val result = repository.register(request)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onRegisterSuccess()  // ← вызываем колбэк
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.message ?: "Ошибка регистрации"
                    )
                }
            }
        }
    }

    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }

    fun validateFields(
        firstName: String,
        lastName: String,
        birthDate: String,
        login: String,
        password: String,
        email: String,
        phoneNumber: String,
        groupSelected: Boolean
    ): String? {
        // ... логика валидации без изменений
        if (firstName.isBlank()) return "Введите имя"
        if (lastName.isBlank()) return "Введите фамилию"
        if (birthDate.isBlank()) return "Введите дату рождения"
        if (!birthDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
            return "Дата в формате YYYY-MM-DD"
        if (!groupSelected) return "Выберите группу"
        if (login.isBlank()) return "Введите логин"
        if (login.length < 3) return "Логин минимум 3 символа"
        if (password.isBlank()) return "Введите пароль"
        if (password.length < 6) return "Пароль минимум 6 символов"
        if (email.isBlank()) return "Введите email"
        if (!email.contains("@")) return "Введите корректный email"
        if (phoneNumber.isBlank()) return "Введите телефон"
        return null
    }
}

data class RegisterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val groups: List<GroupDto> = emptyList()
)