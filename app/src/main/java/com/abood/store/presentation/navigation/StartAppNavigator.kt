package com.abood.store.presentation.navigation

import SearchScreen
import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abood.store.R
import com.abood.store.data.model.store.Products
import com.abood.store.presentation.navigation.componets.BottomNavigationItem
import com.abood.store.presentation.navigation.componets.NewsBottomNavigation
import com.abood.store.presentation.store.cart.CartScreen
import com.abood.store.presentation.store.detailProduct.ProductDetailScreen
import com.abood.store.presentation.store.favorites.FavoritesScreen
//import com.abood.store.presentation.store.favorites.FavoritesScreen
import com.abood.store.presentation.store.home.HomeScreen
import com.abood.store.presentation.store.payment.OrderSuccessScreen
import com.abood.store.presentation.store.payment.componets.PaymentSelectionScreen
import com.abood.store.presentation.store.profile.ProfileScreen
import com.google.gson.Gson
import java.net.URLDecoder


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@SuppressLint("RememberReturnType")
@Composable
fun StartAppNavigator(rootNavController: NavController) {

    val homeText = stringResource(R.string.home)
    val searchText = stringResource(R.string.search)
    val cartText = stringResource(R.string.cart)
    val favoriteText = stringResource(R.string.favorite)
    val profileText = stringResource(R.string.profile)

    val bottomNavigationItems = remember {
        listOf(
            BottomNavigationItem(icon = R.drawable.home, text = homeText),
            BottomNavigationItem(icon = R.drawable.search, text = searchText),
            BottomNavigationItem(icon = R.drawable.add, text = cartText),
            BottomNavigationItem(icon = R.drawable.home, text = favoriteText),
            BottomNavigationItem(icon = R.drawable.profile_icon, text = profileText),
        )
    }

    val navController = rememberNavController()
    val backstackState = navController.currentBackStackEntryAsState().value
    var selectedItem by rememberSaveable {
        mutableStateOf(0)
    }

    selectedItem = remember(key1 = backstackState) {
        when {
            backstackState?.destination?.route?.startsWith(Screen.HomeScreen.route) == true -> 0
            backstackState?.destination?.route?.startsWith(Screen.SearchScreen.route) == true -> 1
            backstackState?.destination?.route?.startsWith(Screen.CardScreen.route) == true -> 2
            backstackState?.destination?.route?.startsWith(Screen.FavoriteScreen.route) == true -> 3
            backstackState?.destination?.route?.startsWith(Screen.ProfileScreen.route) == true -> 4
            else -> 0
        }
    }

    val isBottomBarVisible = remember(key1 = backstackState) {
        backstackState?.destination?.route?.startsWith(Screen.HomeScreen.route) == true ||
                backstackState?.destination?.route?.startsWith(Screen.SearchScreen.route) == true ||
                backstackState?.destination?.route?.startsWith(Screen.CardScreen.route) == true ||
                backstackState?.destination?.route?.startsWith(Screen.FavoriteScreen.route) == true ||
                backstackState?.destination?.route?.startsWith(Screen.ProfileScreen.route) == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isBottomBarVisible) {
                NewsBottomNavigation(
                    items = bottomNavigationItems,
                    selected = selectedItem,
                    onItemClick = { index ->
                        when (index) {
                            0 -> navigationToTop(
                                navController = navController,
                                route = Screen.HomeScreen.route
                            )

                            1 -> navigationToTop(
                                navController = navController,
                                route = Screen.SearchScreen.route
                            )

                            2 -> navigationToTop(
                                navController = navController,
                                route = Screen.CardScreen.route
                            )

                            3 -> navigationToTop(
                                navController = navController,
                                route = Screen.FavoriteScreen.route
                            )

                            4 -> navigationToTop(
                                navController = navController,
                                route = Screen.ProfileScreen.route
                            )
                        }
                    })
            }
        }
    )
    {
        NavHost(
            navController = navController,
            startDestination = Screen.HomeScreen.route,
            modifier = Modifier
                .padding(
                    top = it.calculateTopPadding(),
                    bottom = it.calculateBottomPadding()
                )

        ) {

            composable(route = Screen.HomeScreen.route) {
                HomeScreen(
                    navController = navController
                )
            }
            composable(route = Screen.SearchScreen.route) {
                SearchScreen(navController = navController)
            }


            composable(
                route = Screen.DetailsScreen.route,
                arguments = listOf(navArgument("productJson") { type = NavType.StringType })
            ) { backStackEntry ->
                val encodedJson = backStackEntry.arguments?.getString("productJson")
                val decodedJson = URLDecoder.decode(encodedJson, "UTF-8")
                val product = Gson().fromJson(decodedJson, Products::class.java)

                ProductDetailScreen(
                    product = product,
                )
            }

            composable(route = Screen.FavoriteScreen.route) {
                FavoritesScreen(navController = navController)
            }

            composable(route = Screen.CardScreen.route) {
                CartScreen(navController = navController)
            }

            composable(route = Screen.ProfileScreen.route) {
                ProfileScreen(
                    rootNavController = rootNavController
                )
            }

            composable(
                route = Screen.ChoosePaymentMethodeScreen.route,
                arguments = listOf(navArgument("couponCode") { type = NavType.StringType })
            ) { backStackEntry ->
                val couponCode = backStackEntry.arguments?.getString("couponCode")?.takeIf { it.isNotBlank() }

                PaymentSelectionScreen(
                    couponCode = couponCode,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onCheckoutSuccess = {
                        navController.navigate(Screen.PaymentSuccessScreen.route)
                    }
                )
            }


            composable(route = Screen.PaymentSuccessScreen.route) {
                OrderSuccessScreen {
                    navController.navigate(Screen.HomeScreen.route)
                }
            }


        }
    }}


fun navigationToTop(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.startDestinationId) { inclusive = false }
        launchSingleTop = true
        restoreState = true
    }
}