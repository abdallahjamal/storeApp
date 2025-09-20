package com.abood.store.presentation.navigation



sealed class Screen(val route: String) {


    object AppStarNavigation : Screen(route = "appStarNavigation")
    object AppAuthNavigation : Screen(route = "appAuthNavigation")
    object storeNavigation : Screen(route = "storeNavigation")



    object OnBoardingScreen : Screen(route = "onBoardingScreen")

    object Login : Screen("login")
    object SignUp : Screen("signup")


    object HomeScreen : Screen(route = "home")
    object SearchScreen : Screen(route = "search")
    object CardScreen : Screen(route = "card")
    object NotificationScreen : Screen(route = "notification")

    object ProfileScreen : Screen(route = "profile")
    object FavoriteScreen : Screen(route = "favorite")

//    object ChoosePaymentMethodeScreen : Screen(route = "choosePaymentMethode")
    object PaymentSuccessScreen : Screen(route = "paymentSuccess")



    object DetailsScreen : Screen("details_screen/{productJson}") {
        fun createRoute(productJson: String) = "details_screen/$productJson"
    }
    object ChoosePaymentMethodeScreen : Screen("choosePaymentMethode/{couponCode}") {
        fun createRoute(couponCode: String): String = "choosePaymentMethode/$couponCode"
    }







}
