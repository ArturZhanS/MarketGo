package com.example.marketgo.data1

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.marketgo.data1.local.MarketDatabase
import com.example.marketgo.data1.remote.MarketApi
import com.example.marketgo.data1.remote.repository.BasketRepository
import com.example.marketgo.data1.remote.repository.FavoritesRepository
import com.example.marketgo.data1.remote.repository.NetworkProductsRepository
import com.example.marketgo.data1.remote.repository.OfflineBasketRepository
import com.example.marketgo.data1.remote.repository.OfflineFavoritesRepository
import com.example.marketgo.data1.remote.repository.OfflineOrdersRepository
import com.example.marketgo.data1.remote.repository.OrdersRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository
import com.example.marketgo.data1.remote.repository.UserPreferencesRepository
import com.example.marketgo.work.BasketReminderScheduler

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

interface AppContainer {
    val productsRepository: ProductsRepository
    val basketRepository: BasketRepository
    val userPreferencesRepository: UserPreferencesRepository
    val favoritesRepository: FavoritesRepository
    val ordersRepository: OrdersRepository
    val basketReminderScheduler: BasketReminderScheduler
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val database: MarketDatabase by lazy { MarketDatabase.getDatabase(context) }

    override val productsRepository: ProductsRepository by lazy {
        NetworkProductsRepository(MarketApi.retrofitService)
    }

    override val basketRepository: BasketRepository by lazy {
        OfflineBasketRepository(database.basketDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    override val favoritesRepository: FavoritesRepository by lazy {
        OfflineFavoritesRepository(database.favoriteDao())
    }

    override val ordersRepository: OrdersRepository by lazy {
        OfflineOrdersRepository(database.orderDao())
    }

    override val basketReminderScheduler: BasketReminderScheduler by lazy {
        BasketReminderScheduler(context)
    }
}