package com.abood.store.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.abood.store.data.Converters
import com.abood.store.data.local.dao.FavoriteDao
import com.abood.store.data.local.entity.FavoriteEntity


@Database(
    entities = [FavoriteEntity::class],
    version = 2,
    exportSchema = false
)

@TypeConverters(Converters::class)
abstract class StoreDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}