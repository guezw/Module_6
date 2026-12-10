package com.example.prac3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prac3.domain.usecase.GetTokenUseCase
import com.example.prac3.domain.usecase.LogoutUseCase
import com.example.prac3.presentation.navigation.Screen
import com.example.prac3.presentation.screens.detail.UserDetailScreen
import com.example.prac3.presentation.screens.login.LoginScreen
import com.example.prac3.presentation.screens.users.UsersListScreen
import com.example.prac3.ui.theme.Prac3Theme
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val logoutUseCase: LogoutUseCase by inject()
    private val getTokenUseCase: GetTokenUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Prac3Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(
                        logoutUseCase = logoutUseCase,
                        getTokenUseCase = getTokenUseCase
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavHost(logoutUseCase: LogoutUseCase, getTokenUseCase: GetTokenUseCase) {
    var startDestination by remember { mutableStateOf<Screen>(Screen.Login) }
    var isCheckingAuth by remember { mutableStateOf(true) }

    val activity = LocalActivity.current as? ComponentActivity
    LaunchedEffect(Unit) {
        activity?.lifecycleScope?.launch {
            val token = getTokenUseCase()
            startDestination = if (token != null) Screen.UsersList else Screen.Login
            isCheckingAuth = false
        }
    }

    if (isCheckingAuth) {
        return
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.UsersList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.UsersList.route) {
            UsersListScreen(
                onUserClick = { userId ->
                    navController.navigate(Screen.UserDetail.createRoute(userId))
                }
            )
        }

        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: return@composable
            val activity = LocalActivity.current as? ComponentActivity
            UserDetailScreen(
                userId = userId,
                onLogout = {
                    activity?.lifecycleScope?.launch {
                        logoutUseCase()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
