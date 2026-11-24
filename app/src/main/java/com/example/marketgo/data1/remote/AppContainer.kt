package com.example.marketgo.data1

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.marketgo.data1.local.MarketDatabase
import com.example.marketgo.data1.remote.MarketApi
import com.example.marketgo.data1.remote.repository.BasketRepository
import com.example.marketgo.data1.remote.repository.NetworkProductsRepository
import com.example.marketgo.data1.remote.repository.OfflineBasketRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository
import com.example.marketgo.data1.remote.repository.UserPreferencesRepository

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

interface AppContainer {
    val productsRepository: ProductsRepository
    val basketRepository: BasketRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val productsRepository: ProductsRepository by lazy {
        NetworkProductsRepository(MarketApi.retrofitService)
    }

    override val basketRepository: BasketRepository by lazy {
        OfflineBasketRepository(MarketDatabase.getDatabase(context).basketDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}