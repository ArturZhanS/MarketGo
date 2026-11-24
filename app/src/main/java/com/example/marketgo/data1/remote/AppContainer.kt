package com.example.marketgo.data1

import android.content.Context
import com.example.marketgo.data1.local.MarketDatabase
import com.example.marketgo.data1.remote.MarketApi
import com.example.marketgo.data1.remote.repository.BasketRepository
import com.example.marketgo.data1.remote.repository.NetworkProductsRepository
import com.example.marketgo.data1.remote.repository.OfflineBasketRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository

interface AppContainer {
    val productsRepository: ProductsRepository
    val basketRepository: BasketRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val productsRepository: ProductsRepository by lazy {
        NetworkProductsRepository(MarketApi.retrofitService)
    }

    override val basketRepository: BasketRepository by lazy {
        OfflineBasketRepository(MarketDatabase.getDatabase(context).basketDao())
    }
}