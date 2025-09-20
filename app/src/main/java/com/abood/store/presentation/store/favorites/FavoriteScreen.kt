package com.abood.store.presentation.store.favorites

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abood.store.R
import com.abood.store.data.local.mapper.toFavoriteEntity
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.store.favorites.componts.FavoriteItemCard
import com.abood.store.presentation.store.favorites.handleUI.FavoriteShimmerGrid
import com.abood.store.presentation.store.home.handelUI.HandleResultUI
import com.google.gson.Gson
import java.net.URLEncoder


//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun FavoritesScreentest(
//    viewModel: FavoriteViewModel = hiltViewModel()
//) {
//
//    val favoriteItemsState by viewModel.favoriteItemsState.collectAsState()
//    val actionMessage by viewModel.actionMessage.collectAsState()
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    LaunchedEffect(actionMessage) {
//        actionMessage?.let { message ->
//            snackbarHostState.showSnackbar(
//                message = message,
//                duration = SnackbarDuration.Short
//            )
//            Log.d("TAGFavoritesScreen ",message)
//            viewModel.clearActionMessage()
//        }
//    }
//
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
//            .padding(top = 16.dp)
//    ) {
//            HandleResultUI(
//                state = favoriteItemsState,
//                loadingContent = {
//                    FavoriteShimmerGrid(modifier = Modifier.fillMaxSize())
//                },
//                successContent = { items ->
//                    if (items.isEmpty()) {
//                        Box(
//                            modifier = Modifier.fillMaxSize(),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Text(
//                                text = stringResource(R.string.no_favorite_items),
//                                style = MaterialTheme.typography.bodyLarge,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
//                            )
//                        }
//                    } else {
//                        LazyColumn(
//                            contentPadding = PaddingValues(top = 8.dp),
//                            verticalArrangement = Arrangement.spacedBy(8.dp)
//                        ) {
//                            items(items, key = { it.id }) { item ->
//                                FavoriteItemCard(
//                                    favoriteItem = item,
//                                    onDeleteClick = { productIdToDelete ->
//                                        viewModel.deleteFavorite(productIdToDelete)
//                                    }
//                                )
//                            }
//                        }
//                    }
//                }
//            )
//        }
//}



@Composable
fun FavoritesScreen(
    viewModel: FavoriteViewModelTest = hiltViewModel(),
    navController: NavController,
) {

    LaunchedEffect(Unit) {
        viewModel.loadFavoriteProducts()
    }

    val favoriteProducts by viewModel.favoriteProducts.collectAsState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        if (favoriteProducts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_favorite_items),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteProducts, key = { it.id }) { item ->
                    FavoriteItemCard(
                        favoriteItem = item.toFavoriteEntity(),
                        onDeleteClick = { productIdToDelete ->
                            viewModel.removeFromFavorites(productIdToDelete)
                        },
                        clickItem = {
                            val json = URLEncoder.encode(
                                Gson().toJson(item),
                                "UTF-8"
                            )
                            navController.navigate(
                                Screen.DetailsScreen.createRoute(
                                    json
                                )
                            )

                        }
                    )
                }
            }
        }
    }
}
