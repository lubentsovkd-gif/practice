package ci.nsu.mobile.auth.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import ci.nsu.mobile.auth.data.repository.AuthRepository
import ci.nsu.mobile.auth.data.remote.RetrofitClient
import ci.nsu.mobile.auth.data.remote.TokenManager
import ci.nsu.mobile.auth.data.remote.UserManager
import ci.nsu.mobile.auth.ui.screen.login.LoginScreen
import ci.nsu.mobile.auth.ui.screen.login.LoginViewModel
import ci.nsu.mobile.auth.ui.screen.register.RegisterScreen
import ci.nsu.mobile.auth.ui.screen.register.RegisterViewModel
import ci.nsu.mobile.domain.interfaces.AuthNavigator

fun NavGraphBuilder.authGraph(
    navController: NavController,
    authNavigator: AuthNavigator,
    tokenManager: TokenManager,
    userManager: UserManager,
    retrofitClient: RetrofitClient
) {
    val authRepository = AuthRepository(tokenManager, userManager, retrofitClient)

    composable("login") {
        val viewModel = remember {
            LoginViewModel(
                repository = authRepository,
                onLoginSuccess = { userId ->
                    authNavigator.onLoginSuccess(userId)
                }
            )
        }
        LoginScreen(
            viewModel = viewModel,
            onRegisterClick = {
                navController.navigate("register")
            }
        )
    }

    composable("register") {
        val viewModel = remember {
            RegisterViewModel(
                repository = authRepository,
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
        RegisterScreen(
            viewModel = viewModel,
            onBackClick = {
                navController.popBackStack()
            }
        )
    }
}