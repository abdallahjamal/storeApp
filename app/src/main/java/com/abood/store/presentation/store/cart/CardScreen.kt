package com.abood.store.presentation.store.cart

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abood.store.R
import com.abood.store.presentation.navigation.Screen
import com.abood.store.presentation.store.cart.componets.CartItemCard
import com.abood.store.presentation.store.cart.componets.CartSummary
import com.abood.store.presentation.store.cart.handleUI.CartShimmerCard
import com.abood.store.presentation.store.cart.handleUI.CartShimmerGrid
import com.abood.store.presentation.store.compont.EmptyScreen
import com.abood.store.presentation.store.home.handelUI.HandleResultUI
import com.abood.store.utils.UiState





@Composable
fun CartScreen(
    cartViewModel: CartViewModel = hiltViewModel(),
    navController: NavController
) {
    val cartState by cartViewModel.cartState.collectAsState()
    val actionMessage by cartViewModel.actionMessage.collectAsState()
    val deletingItemIds by cartViewModel.deletingItemIds.collectAsState()
    val isApplyingCoupon by cartViewModel.isApplyingCoupon.collectAsState()
    val totalQuantity by cartViewModel.totalQuantity.collectAsState()
    val subtotal by cartViewModel.subtotal.collectAsState()
    val totalDiscount by cartViewModel.totalDiscount.collectAsState()
    val totalAfterDiscount by cartViewModel.totalAfterDiscount.collectAsState()
    val appliedCouponCode by cartViewModel.appliedCouponCode.collectAsState()
    val isInternetAvailable by cartViewModel.isInternetAvailable.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { message ->
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
            cartViewModel.clearActionMessage()
        }
    }

    LaunchedEffect(Unit) {
        cartViewModel.loadCartOnce()
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HandleResultUI(
                state = cartState,
                loadingContent = {
                    CartShimmerGrid(modifier = Modifier.fillMaxSize())
                },
                successContent = { cartResponseData ->
                    val items = cartResponseData.cartItems

                    if (items.isEmpty()) {
                        EmptyCard()
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                items(items, key = { it.id }) { cartItem ->
                                    CartItemCard(
                                        cartItem = cartItem,
                                        isLoading = deletingItemIds.contains(cartItem.id),
                                        onRemoveClick = {
                                            cartViewModel.deleteCartItem(cartItem.id)
                                        }
                                    )
                                }
                            }

                            Divider(thickness = 1.dp)

                            CartSummary(
                                totalQuantity = totalQuantity,
                                subtotal = subtotal,
                                totalDiscount = totalDiscount,
                                totalAfterDiscount = totalAfterDiscount,
                                appliedCouponCode = appliedCouponCode,
                                isApplyingCoupon = isApplyingCoupon,
                                onApplyCoupon = { couponCode ->
                                    cartViewModel.applyCoupon(couponCode)
                                },
                                isCartSuccess = cartState is UiState.Success,
                                onProceedToCheckout = {
                                    val couponCode = appliedCouponCode ?: ""
                                    Log.d("TAG",couponCode)
                                    navController.navigate(Screen.ChoosePaymentMethodeScreen.createRoute(couponCode))
//                                    navController.navigate("${Screen.ChoosePaymentMethodeScreen.route}/${appliedCouponCode ?: ""}")
                                }
                            )
                        }
                    }
                },
                errorContent = { error ->
                    if (!isInternetAvailable){
                        EmptyScreen(stringResource(id = R.string.no_internet_connection))
                    }else{
                        EmptyScreen(error.message ?: "حدث خطأ")
                    }
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun EmptyCard() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.empty_card),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }

}




