package com.abood.store.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.abood.store.presentation.auth.login.LoginScreen
import com.abood.store.presentation.auth.signup.SignUpScreen
import com.abood.store.presentation.onboarding.OnBoardingScreen
import com.abood.store.presentation.viewModel.OnBoardingMVM


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun AppNavigation(
    startNavigation: String,
    ) {

    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startNavigation) {


        navigation(
            route = Screen.AppStarNavigation.route,
            startDestination = Screen.OnBoardingScreen.route
        ) {
            composable(route = Screen.OnBoardingScreen.route) {
                val viewModel: OnBoardingMVM = hiltViewModel()
                OnBoardingScreen(viewModel::onEvent, navController = navController)
            }
        }

        navigation(
            route = Screen.AppAuthNavigation.route,
            startDestination = Screen.SignUp.route
        ) {
            composable(route = Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.storeNavigation.route) {
                            popUpTo(Screen.AppAuthNavigation.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onSignupScreen = {
                        navController.navigate(Screen.SignUp.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(route = Screen.SignUp.route) {
                SignUpScreen(
                    onSignupSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.SignUp.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onLoginScreen = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.SignUp.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

        }

        navigation(
            route = Screen.storeNavigation.route,
            startDestination = Screen.HomeScreen.route
        ) {
            composable(route = Screen.HomeScreen.route) {
                StartAppNavigator(navController)
            }
        }

    }
}
