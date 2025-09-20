package com.abood.store.data.local.mapper

import com.abood.store.data.local.entity.FavoriteEntity
import com.abood.store.data.model.store.Products


fun Products.toFavoriteEntity(): FavoriteEntity {
    return FavoriteEntity(
        productId = id,
        name = name,
        name_ar = name_ar,
        price = price,
        imageUrl = imageUrl,
        description = description,
        description_ar = description_ar,
        availableSizes = availableSizes
    )
}

fun FavoriteEntity.toProduct(): Products {
    return Products(
        id = productId,
        name = name,
        name_ar = name_ar,
        type = "",
        type_ar = "",
        price = price,
        imageUrl = imageUrl,
        categoryId = "",
        description = description,
        description_ar = description_ar,
        rating = null,
        numberOfReviews = null,
        availableSizes = availableSizes
    )
}