package com.example.prac2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prac2.data.di.NetworkModule
import com.example.prac2.data.local.TokenManager
import com.example.prac2.data.repository.AuthRepository
import com.example.prac2.data.repository.NobelRepositoryImpl
import com.example.prac2.data.remote.api.Prac5Api
import com.example.prac2.domain.usecase.GetNobelPrizesUseCase
import com.example.prac2.domain.usecase.LoginUseCase
import com.example.prac2.domain.usecase.ToggleFavoritePrizeUseCase
import com.example.prac2.presentation.screen.LoginScreen
import com.example.prac2.presentation.screen.NobelListScreen
import com.example.prac2.presentation.viewmodel.LoginViewModel
import com.example.prac2.presentation.viewmodel.LoginViewModelFactory
import com.example.prac2.presentation.viewmodel.NobelListViewModel
import com.example.prac2.presentation.viewmodel.NobelListViewModelFactory
import com.example.prac2.ui.theme.Prac2Theme

class MainActivity : ComponentActivity() {
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tokenManager = TokenManager(applicationContext)
        enableEdgeToEdge()
        setContent {
            Prac2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(tokenManager = tokenManager)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(tokenManager: TokenManager) {
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        startDestination = if (tokenManager.isLoggedIn()) {
            "nobel_list"
        } else {
            "login"
        }
    }

    startDestination?.let { destination ->
        NavHost(
            navController = navController,
            startDestination = destination
        ) {
            composable("login") {
                val context = LocalContext.current
                val tm = remember { TokenManager(context) }
                val client = remember { NetworkModule.provideHttpClient { tm.getToken() } }
                val api = remember { Prac5Api(client) }
                val authRepository = remember { AuthRepository(api, tm) }
                val loginUseCase = remember { LoginUseCase(authRepository) }

                val viewModel: LoginViewModel = viewModel(
                    factory = LoginViewModelFactory(loginUseCase)
                )

                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate("nobel_list") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            composable("nobel_list") {
                val context = LocalContext.current
                val tm = remember { TokenManager(context) }
                val client = remember { NetworkModule.provideHttpClient { tm.getToken() } }
                val api = remember { Prac5Api(client) }
                val nobelRepository = remember { NobelRepositoryImpl(api) }
                val getNobelPrizesUseCase = remember { GetNobelPrizesUseCase(nobelRepository) }
                val toggleFavoritePrizeUseCase = remember { ToggleFavoritePrizeUseCase(nobelRepository) }

                val viewModel: NobelListViewModel = viewModel(
                    factory = NobelListViewModelFactory(
                        getNobelPrizesUseCase = getNobelPrizesUseCase,
                        toggleFavoritePrizeUseCase = toggleFavoritePrizeUseCase
                    )
                )

                NobelListScreen(
                    onLaureateClick = { laureateId ->
                        // Can navigate to detail screen if needed
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}
