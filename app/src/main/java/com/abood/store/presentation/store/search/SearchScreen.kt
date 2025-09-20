import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abood.store.R
import com.abood.store.data.model.store.Products
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.store.home.componets.ProductRowItem
import com.abood.store.presentation.store.search.SearchEvent
import com.abood.store.presentation.store.search.SearchEventI
import com.abood.store.presentation.store.search.SearchViewModel
import com.google.gson.Gson
import java.net.URLEncoder



@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel(),
    navController: NavController
) {
    val searchState = viewModel.state

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
    ) {
        OutlinedTextField(
            value = searchState.query,
            onValueChange = { viewModel.onEvent(SearchEventI.UpdateQuery(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text(stringResource(R.string.search_products)) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
            trailingIcon = {
                if (searchState.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onEvent(SearchEventI.ClearSearch) }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { viewModel.onEvent(SearchEventI.PerformSearch) }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                cursorColor = MaterialTheme.colorScheme.primary,
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {


            searchState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            searchState.noInternet -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        searchState.error ?: stringResource(id = R.string.no_internet_connection),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
//                    Button(onClick = { viewModel.onEvent(SearchEventI.RetryLoadProducts) }) {
//                        Text("إعادة المحاولة")
//                    }
                }
            }

            searchState.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(searchState.error, color = MaterialTheme.colorScheme.error)
                }
            }

            searchState.results.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (searchState.query.isEmpty()) stringResource(id = R.string.start_search)
                        else "${stringResource(id = R.string.start_search_result)} '${searchState.query}'",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }


            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(searchState.results) { product ->
                        ProductRowItem(product = product,
                            onClick = {
                                Log.d("SearchScreen", "Navigating with product: ${product.name} (ID: ${product.id})")
                                val json = URLEncoder.encode(Gson().toJson(product), "UTF-8")
                                navController.navigate(Screen.DetailsScreen.createRoute(json))
                            })
                    }
                }
            }
        }
    }
}



//@Composable
//fun SearchScreen1(
//    viewModel: SearchViewModel = hiltViewModel(),
//    navController: NavController
//) {
//    val searchState = viewModel.state
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
//            .padding(top = 16.dp)
//    ) {
//        OutlinedTextField(
//            value = searchState.query,
//            onValueChange = { viewModel.onEvent(SearchEvent.UpdateQuery(it)) },
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp),
//            placeholder = { Text("Search products...") },
//            leadingIcon = {
//                Icon(
//                    Icons.Default.Search,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.onSurface
//                )
//            },
//            trailingIcon = {
//                if (searchState.query.isNotEmpty()) {
//                    IconButton(onClick = { viewModel.onEvent(SearchEvent.ClearSearch) }) {
//                        Icon(
//                            Icons.Default.Clear,
//                            contentDescription = "Clear search",
//                            tint = MaterialTheme.colorScheme.onSurface
//                        )
//                    }
//                }
//            },
//            singleLine = true,
//            shape = RoundedCornerShape(12.dp),
//            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
//            keyboardActions = KeyboardActions(
//                onSearch = { viewModel.onEvent(SearchEvent.PerformSearch) }
//            ),
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedBorderColor = MaterialTheme.colorScheme.primary,
//                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
//                focusedContainerColor = MaterialTheme.colorScheme.surface,
//                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
//                cursorColor = MaterialTheme.colorScheme.primary,
//            )
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        when {
//            searchState.isLoading -> {
//                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
//                }
//            }
//            searchState.error != null -> {
//                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                    Text(searchState.error, color = MaterialTheme.colorScheme.error)
//                }
//            }
//            searchState.results.isEmpty() -> {
//                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                    Text(
//                        if (searchState.query.isEmpty()) "Start typing to search"
//                        else "No results found for '${searchState.query}'",
//                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
//                    )
//                }
//            }
//            else -> {
//                LazyColumn(
//                    modifier = Modifier.fillMaxSize(),
//                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
//                    verticalArrangement = Arrangement.spacedBy(16.dp)
//                ) {
//                    items(searchState.results) { product ->
//                        ProductRowItem(product = product,
//                            onClick = {
//                                Log.d("SearchScreen", "Navigating with product: ${product.name} (ID: ${product.id})")
//                                val json = URLEncoder.encode(Gson().toJson(product), "UTF-8")
//                                navController.navigate(Screen.DetailsScreen.createRoute(json))
////                            navigateToDetails(product.id)
////                                navController.currentBackStackEntry?.savedStateHandle?.set("product", product)
//                            })
//                    }
//                }
//            }
//        }
//    }
//}