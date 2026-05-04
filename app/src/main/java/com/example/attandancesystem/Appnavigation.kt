package com.example.attandancesystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

import com.example.attandancesystem.pages.HomeScreen
import com.example.attandancesystem.pages.LoginScreen
import com.example.attandancesystem.pages.ProfileScreen
import com.example.attandancesystem.pages.RegistrationScreen
import com.example.attandancesystem.services.SessionManager

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current

    // 🔥 Check login
    val startDestination = if (SessionManager.isLoggedIn(context)) {
        "home"
    } else {
        "login" // or "register"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable("login") {
            LoginScreen(navController)
        }

        composable("register") {
            RegistrationScreen(navController)
        }

        composable("home") {
            HomeScreen(
                viewModel = viewModel(),
                navController = navController,
                profileViewModel = viewModel()
            )

        }

        composable("profile") {
            ProfileScreen(navController,viewModel(),profileViewModel = viewModel())
        }



    }
}