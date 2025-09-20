package com.abood.store.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val name: String,
    val name_ar: String,
    val price: Double,
    val imageUrl: String,
    val description: String?,
    val description_ar: String?,
    val availableSizes: List<String>
)