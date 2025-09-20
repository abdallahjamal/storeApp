package com.abood.store.di

import android.app.Application
import android.content.Context
import androidx.room.Room
//import androidx.room.Room
import com.abood.store.data.api.AuthApiService
import com.abood.store.data.api.KtorAuthApi
import com.abood.store.data.api.StoreApiService
import com.abood.store.data.local.StoreDatabase
import com.abood.store.data.local.dao.FavoriteDao
import com.abood.store.data.local.source.LocalFavoriteDataSource
import com.abood.store.data.manger.PreferencesManagerImpl
import com.abood.store.data.repository.AuthRepositoryImpl
import com.abood.store.data.repository.FavoriteRepositoryImpl
import com.abood.store.data.repository.StoreRepositoryImpl
//import com.abood.store.data.repository.StoreRepository
import com.abood.store.domin.manger.LocalUserManger
import com.abood.store.domin.model.AppUseCase
import com.abood.store.domin.model.FavoriteUseCase
import com.abood.store.domin.repository.AuthRepository
import com.abood.store.domin.repository.FavoriteRepository
import com.abood.store.domin.repository.StoreRepository
import com.abood.store.domin.use_case.Favorite.AddFavoriteUseCase
import com.abood.store.domin.use_case.Favorite.GetFavoritesUseCase
import com.abood.store.domin.use_case.Favorite.IsFavoriteUseCase
import com.abood.store.domin.use_case.Favorite.RemoveFavoriteUseCase
import com.abood.store.domin.use_case.auth.ReadAppLoginUseCase
import com.abood.store.domin.use_case.auth.ReadAppUserUseCase
import com.abood.store.domin.use_case.auth.ReadAuthTokenUseCase
import com.abood.store.domin.use_case.auth.SaveAppLoginUseCase
import com.abood.store.domin.use_case.auth.SaveAppUserUseCase
import com.abood.store.domin.use_case.auth.SaveAuthTokenUseCase
import com.abood.store.domin.use_case.onboarding.ReadAppEntryUseCase
import com.abood.store.domin.use_case.onboarding.SaveAppEntryUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {


    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StoreDatabase {
        return Room.databaseBuilder(
            context,
            StoreDatabase::class.java,
            "store_database"
        ).build()
    }



    @Provides
    fun provideFavoriteDao(database: StoreDatabase): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(): AuthApiService = KtorAuthApi()

    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApiService): AuthRepository = AuthRepositoryImpl(api)


    @Provides
    @Singleton
    fun provideStoreApiService(): StoreApiService = KtorAuthApi()

    @Provides
    @Singleton
    fun provideStoreRepository(api: StoreApiService): StoreRepository = StoreRepositoryImpl(api)





    @Provides
    @Singleton
    fun provideLocalUserManger(
        application: Application,
    )
            : LocalUserManger =
        PreferencesManagerImpl(application)

    @Provides
    @Singleton
    fun provideFavoriteRepository(
        localFavoriteDataSource: LocalFavoriteDataSource,
        storeRepository: StoreRepository
    ): FavoriteRepository = FavoriteRepositoryImpl(localFavoriteDataSource,storeRepository)


    @Provides
    @Singleton
    fun provideAppEntryUseCases(
        localUserManger: LocalUserManger,
    ) = AppUseCase(
        readAppEntry = ReadAppEntryUseCase(localUserManger),
        saveAppEntry = SaveAppEntryUseCase(localUserManger),
        readAppLogin = ReadAppLoginUseCase(localUserManger),
        saveAppLogin = SaveAppLoginUseCase(localUserManger),
        saveAuthToken = SaveAuthTokenUseCase(localUserManger),
        readAuthToken = ReadAuthTokenUseCase(localUserManger),
        saveAuthUser = SaveAppUserUseCase(localUserManger),
        readAuthUser = ReadAppUserUseCase(localUserManger),
    )


    @Provides
    @Singleton
    fun provideFavoriteUseCases(
         repository: FavoriteRepository
    ) = FavoriteUseCase(
        addFavoriteUseCase = AddFavoriteUseCase(repository),
        removeFavoriteUseCase = RemoveFavoriteUseCase(repository),
        getFavoritesUseCase = GetFavoritesUseCase(repository),
        isFavoriteUseCase = IsFavoriteUseCase(repository)
    )
}
