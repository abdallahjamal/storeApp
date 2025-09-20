package com.abood.store.data.model.store.copone

import kotlinx.serialization.Serializable

@Serializable
data class ApplyCouponRequest(
    val couponCode: String
)