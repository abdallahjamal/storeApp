package com.abood.store.presentation.store.home

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.abood.store.R
import com.abood.store.data.model.store.NewSliderContent
import com.abood.store.data.model.store.favorite.FavoriteItem
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.store.home.componets.CategoriesSection
import com.abood.store.presentation.store.home.componets.NewReleaseSlider
import com.abood.store.presentation.store.home.componets.ProductSection
import com.abood.store.presentation.store.home.componets.SearchField
import com.abood.store.presentation.store.compont.EmptyScreen
import com.abood.store.presentation.store.favorites.FavoriteViewModel
import com.abood.store.presentation.store.favorites.FavoriteViewModelTest
import com.abood.store.presentation.store.home.handelUI.HandleResultUI
import com.abood.store.presentation.store.home.handelUI.ProductShimmerGrid
import com.abood.store.utils.UiState
import com.google.gson.Gson
import java.net.URLEncoder


@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
//    favoriteViewModel: FavoriteViewModel = hiltViewModel()
    favoriteViewModel: FavoriteViewModelTest = hiltViewModel(),

    ) {
    val categoriesState = viewModel.categoryState
    val productsState = viewModel.productsState
    val currentSelectedCategoryId by viewModel.selectedCategoryId.collectAsState()
//    val favoriteProductIds by favoriteViewModel.favoriteProductIds.collectAsState()

    val favoriteProducts by favoriteViewModel.favoriteProducts.collectAsState()

    LaunchedEffect(Unit) {
        favoriteViewModel.loadFavoriteProducts()
    }



    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                viewModel.retry()
            }

            override fun onLost(network: Network) {

            }
        }

        val request = NetworkRequest.Builder().build()
        connectivityManager.registerNetworkCallback(request, callback)

        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

//    DisposableEffect(lifecycleOwner) {
//        val observer = LifecycleEventObserver { _, event ->
//            if (event == Lifecycle.Event.ON_RESUME) {
//                favoriteViewModel.fetchFavoriteItems()
//            }
//        }
//        lifecycleOwner.lifecycle.addObserver(observer)
//
//        onDispose {
//            lifecycleOwner.lifecycle.removeObserver(observer)
//        }
//    }

    val newReleaseItems = remember {
        listOf(
            NewSliderContent(R.drawable.splashone, "New Release", "Nike Air Max Plus", "Shop Now"),
            NewSliderContent(
                R.drawable.splashtwo,
                "Limited Edition",
                "Adidas Ultraboost 22",
                "Explore"
            ),
            NewSliderContent(R.drawable.splashthree, "Exclusive Offer", "Puma RS-X Bold", "Explore")
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            SearchField {
                navController.navigate(Screen.SearchScreen.route)
            }
        }

        item {
            NewReleaseSlider(newReleaseItems)
        }

        item {
            HandleResultUI(
                state = categoriesState,
                successContent = { categories ->
                    if (currentSelectedCategoryId == null && categories.isNotEmpty()) {
                        viewModel.filterProductsByCategory(categories.first().id)
                    }

                    CategoriesSection(
                        categories = categories,
                        selectedCategoryId = currentSelectedCategoryId,
                        onCategorySelected = { categoryId ->
                            viewModel.filterProductsByCategory(categoryId)
                        }
                    )
                }
            )
        }

        item {
            Text(
                text = stringResource(R.string.recommended_for_you),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            HandleResultUI(
                state = productsState,
                loadingContent = { ProductShimmerGrid() },
                errorContent = { error ->
                    EmptyScreen(error.message ?: "حدث خطأ")
                },
                successContent = { products ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        products.chunked(2).forEach { rowProducts ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                rowProducts.forEach { product ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ProductSection(
                                            product = product,
                                            onClick = {
                                                val json = URLEncoder.encode(
                                                    Gson().toJson(product),
                                                    "UTF-8"
                                                )
                                                navController.navigate(
                                                    Screen.DetailsScreen.createRoute(
                                                        json
                                                    )
                                                )
                                            },
//                                            isFavorite = favoriteProductIds.contains(product.id),
                                            isFavorite = favoriteProducts.any { it.id == product.id },
                                            onFavoriteClick = { productId, isCurrentlyFavorite ->
                                                if (isCurrentlyFavorite) {
                                                    favoriteViewModel.removeFromFavorites(productId)
                                                } else {
                                                    favoriteViewModel.addToFavorites(product)
                                                }
                                            }

                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

