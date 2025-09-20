package com.abood.store.data.model.store.cart
import kotlinx.serialization.Serializable

@Serializable
data class AddUpdateCartRequest(
    val productId: String,
    val quantity: Int,
    val size: String? = null
)

//@Serializable
//data class AddUpdateCartRequest(
//    val productId: String,
//    val quantity: Int,
//    val size: String? = null,
//    // 🆕 أضف هذه الحقول
//    val productName: String,
//    val productPrice: String,
//    val productImageUrl: String? = null // أضفه إذا كان الـ backend يتوقعه
//)