package com.abood.store.presentation.onboarding


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.abood.store.R
import com.abood.store.domin.model.Page
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.onboarding.compontes.NextBackButton
import kotlinx.coroutines.launch

@Composable
fun OnBoardingScreen(
    event: (OnBoardingEvent, () -> Unit) -> Unit,
    navController: NavController
) {
    val pages = listOf(
        Page(
            title = "Explore",
            description = "Discover new and exciting photos and videos from around the world.",
            image = R.drawable.splashone
        ),
        Page(
            title = "Share Your Moments",
            description = "Easily capture and share your photos and videos with friends and followers.",
            image = R.drawable.splashtwo
        ),
        Page(
            title = "Connect with Others",
            description = "Follow your friends and favorite accounts, and engage with their posts.",
            image = R.drawable.splashthree
        )
    )
    val pageState = rememberPagerState(initialPage = 0) { pages.size }
    val currentPage = pageState.currentPage
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pageState) { position ->
            OnBoardingPage(pages[position])
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PageIndicator(pageSize = pages.size, selectedPage = currentPage)

            NextBackButton(
                currentPage = currentPage,
                onNextClick = {
                    scope.launch {
                        pageState.animateScrollToPage(currentPage + 1)
                    }
                },
                onBackClick = {
                    scope.launch {
                        pageState.animateScrollToPage(currentPage - 1)
                    }
                },
                onGetStartClick = {
                    event(OnBoardingEvent.SaveAppEntry) {
                        navController.navigate(Screen.AppAuthNavigation.route) {
                            popUpTo(Screen.OnBoardingScreen.route) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}