package com.abood.store.data.model.store.copone

import com.abood.store.data.model.store.cart.CartItemApi
import kotlinx.serialization.Serializable

@Serializable
data class CartResponseData(
    val cartItems: List<CartItemApi>,
    val appliedCouponCode: String? = null,
    val totalDiscount: Double,
    val subtotal: Double,
    val totalAfterDiscount: Double
)