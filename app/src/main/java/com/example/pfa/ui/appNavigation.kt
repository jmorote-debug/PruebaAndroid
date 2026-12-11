
package com.example.pfa.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import android.net.Uri
import com.example.pfa.ui.pantallas.HomeScreen
import com.example.pfa.ui.pantallas.MemeDetailScreen
import com.example.pfa.ui.pantallas.CreateMemeScreen
import com.example.pfa.ui.pantallas.VentanaDeAjustes
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pfa.di.AppModule
import com.example.pfa.ui.auth.LoginScreen
import com.example.pfa.ui.auth.RegisterScreen
import com.example.pfa.ui.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel = remember {
        AuthViewModel(AppModule.provideAuthRepository())
    }

    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            navController.navigate("home") {
                popUpTo("login") {
                    inclusive = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onRegisterClick = {
                    navController.navigate("register")
                },
                errorMessage = errorMessage
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterClick = { username, email, password ->
                    authViewModel.register(email, password, username)
                },
                onLoginClick = {
                    navController.popBackStack()
                },
                errorMessage = errorMessage
            )
        }

        composable("home") {
            HomeScreen(
                onMemeClick = { id -> navController.navigate("memeDetail/${Uri.encode(id)}") },
                onCreateClick = { navController.navigate("createMeme") },
                onSettings = { navController.navigate("settings") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("memeDetail/{memeId}", arguments = listOf(navArgument("memeId") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("memeId") ?: return@composable
            MemeDetailScreen(id, onBack = { navController.popBackStack() })
        }
        composable("createMeme") {
            CreateMemeScreen(onBack = { navController.popBackStack() }, onPublished = { navController.popBackStack() })
        }
        composable("settings") {
            Column(Modifier.safeDrawingPadding()) {
                TextButton(onClick = { navController.popBackStack() }) { Text("← Volver") }
                VentanaDeAjustes()
            }
        }
    }
}
