package ci.nsu.mobile.domain.interfaces

interface AuthNavigator {
    fun navigateToLogin()
    fun navigateToRegister()
    fun onLoginSuccess(userId: Long)
    fun onLogout()
}