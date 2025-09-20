package com.abood.store.data.model.store

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import android.os.Parcelable
import kotlinx.parcelize.Parcelize



@Serializable
@Parcelize
data class Products(
    @SerialName("_id") val id: String,
    val name: String,
    val name_ar: String,
    val type: String,
    val type_ar: String,
    val price: Double,
    val imageUrl: String,
    val categoryId: String,
    val description: String?,
    val description_ar: String?,
    val rating: Double?,
    val numberOfReviews: Int?,
    val availableSizes: List<String>
):Parcelable


