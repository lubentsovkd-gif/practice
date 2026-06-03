package ci.nsu.mobile.auth.data.remote

import android.content.Context
import android.content.SharedPreferences

class TokenManager(
    private val context: Context
) {
    companion object {
        private const val PREF_NAME = "auth_prefs"
        private const val KEY_TOKEN = "jwt_token"
    }

    // Инициализация в момент создания объекта
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) { prefs.edit().putString(KEY_TOKEN, value).apply() }

    fun clearToken() {
        prefs.edit().remove(KEY_TOKEN).apply()
    }
}