package ci.nsu.mobile.domain.interfaces

sealed class AuthState {
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    data class UserLoaded(val userId: Long) : AuthState()
    data class Error(val message: String) : AuthState()
}