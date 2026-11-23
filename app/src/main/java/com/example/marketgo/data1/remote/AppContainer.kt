package com.example.marketgo.data1

import com.example.marketgo.data1.remote.MarketApi
import com.example.marketgo.data1.remote.repository.NetworkProductsRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository

interface AppContainer {
    val productsRepository: ProductsRepository
}

class DefaultAppContainer : AppContainer {

    override val productsRepository: ProductsRepository by lazy {
        NetworkProductsRepository(MarketApi.retrofitService)
    }
}