package ci.nsu.mobile.auth.data.repository

import ci.nsu.mobile.auth.data.remote.RetrofitClient
import ci.nsu.mobile.auth.data.remote.TokenManager
import ci.nsu.mobile.auth.data.remote.UserManager
import ci.nsu.mobile.domain.models.GroupDto
import ci.nsu.mobile.domain.models.RegisterRequest
import ci.nsu.mobile.domain.models.UserDto
import ci.nsu.mobile.domain.utils.Result

class AuthRepository(
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val retrofitClient: RetrofitClient
) {
    // Используем api из retrofitClient
    private val api get() = retrofitClient.authApi

    suspend fun login(login: String, password: String): Result<String> {
        return try {
            val credentials = mapOf("login" to login, "password" to password)
            val response = api.login(credentials)
            tokenManager.token = response.token

            val users = api.getUsers()
            val currentUser = users.find { it.login == login }
            currentUser?.id?.let { id ->
                userManager.setCurrentUser(id.toLong())
            }

            Result.Success(response.token)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<Unit> {
        return try {
            api.register(request)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getUsers(): Result<List<UserDto>> {
        return try {
            Result.Success(api.getUsers())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getGroups(): Result<List<GroupDto>> {
        return try {
            Result.Success(api.getGroups())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getCurrentUserId(): Long? = userManager.getCurrentUserId()
}