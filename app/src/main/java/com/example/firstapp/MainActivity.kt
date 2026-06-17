package com.example.firstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firstapp.domain.repository.AuthRepository
import com.example.firstapp.ui.screens.LoginRoute
import com.example.firstapp.ui.screens.MainAppScreen
import com.example.firstapp.ui.screens.SignUpRoute
import com.example.firstapp.utils.SyncScheduler
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RootNavigation()
        }
    }
}

@Composable
fun RootNavigation() {
    val navController = rememberNavController()
    val authRepository: AuthRepository = koinInject()
    val context = LocalContext.current

    var isCheckingAuth by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf("auth_login") }

    LaunchedEffect(Unit) {
        val token = authRepository.getToken()
        if (!token.isNullOrEmpty()) {
            startDestination = "main_app"
            
            SyncScheduler.setupPeriodicSync(context)
            SyncScheduler.startImmediateSync(context)
        } else {
            startDestination = "auth_login"
        }
        isCheckingAuth = false
    }

    if (isCheckingAuth) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(navController = navController, startDestination = startDestination) {

            composable("auth_login") {
                LoginRoute(
                    onLoginSuccess = {
                        
                        SyncScheduler.setupPeriodicSync(context)
                        SyncScheduler.startImmediateSync(context)

                        navController.navigate("main_app") {
                            popUpTo("auth_login") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToSignUp = { navController.navigate("auth_signup") }
                )
            }

            composable("auth_signup") {
                SignUpRoute(
                    onSignUpSuccess = {
                        
                        SyncScheduler.setupPeriodicSync(context)
                        SyncScheduler.startImmediateSync(context)

                        navController.navigate("main_app") {
                            popUpTo("auth_signup") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable("main_app") {
                MainAppScreen(
                    onLogout = {
                        
                        navController.navigate("auth_login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }}