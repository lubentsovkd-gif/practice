package ci.nsu.mobile.auth.data.remote

import android.content.Context
import android.content.SharedPreferences
import ci.nsu.mobile.domain.interfaces.AuthManager
import ci.nsu.mobile.domain.interfaces.AuthState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserManager(
    private val context: Context
) : AuthManager {

    companion object {
        private const val PREF_NAME = "user_prefs"
        private const val KEY_USER_ID = "user_id"
    }

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // Flow для наблюдения за состоянием авторизации
    private val _authState = MutableStateFlow<AuthState>(
        if (isLoggedIn()) AuthState.Authenticated
        else AuthState.Unauthenticated
    )
    val authState = _authState.asStateFlow()

    private var currentUserId: Long
        get() = prefs.getLong(KEY_USER_ID, -1L)
        set(value) {
            prefs.edit().putLong(KEY_USER_ID, value).apply()
            _authState.value = if (value != -1L) AuthState.Authenticated
            else AuthState.Unauthenticated
        }

    // Реализация методов интерфейса AuthManager
    override fun getCurrentUserId(): Long? {
        val id = currentUserId
        return if (id != -1L) id else null
    }

    override fun isLoggedIn(): Boolean = currentUserId != -1L

    override fun logout() {
        currentUserId = -1L
        _authState.value = AuthState.Unauthenticated
    }

    override fun observeAuthState(): Flow<AuthState> = authState

    fun setCurrentUser(userId: Long) {
        currentUserId = userId
    }
}