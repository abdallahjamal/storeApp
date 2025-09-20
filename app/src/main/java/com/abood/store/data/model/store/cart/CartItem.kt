package com.abood.store.data.model.store.cart

import android.os.Parcelable
import com.abood.store.data.model.store.Products
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CartItemApi(
    @SerialName("_id") val id: String,
    val productId: String,
    val quantity: Int,
    val size: String? = null,
    val productName: String? = null,
    val productPrice: Double? = null,
    val productImageUrl: String? = null
)




@Parcelize
data class CartItem(
    val id: String,
    val product: Products,
    var quantity: Int,
    val selectedSize: String?
) : Parcelable

