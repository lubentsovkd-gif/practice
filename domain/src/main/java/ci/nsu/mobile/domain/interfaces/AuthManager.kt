package ci.nsu.mobile.domain.interfaces

import kotlinx.coroutines.flow.Flow

interface AuthManager {
    fun getCurrentUserId(): Long?
    fun isLoggedIn(): Boolean
    fun logout()
    fun observeAuthState(): Flow<AuthState>
}