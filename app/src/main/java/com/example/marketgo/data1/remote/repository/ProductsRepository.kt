package com.example.marketgo.data1.remote.repository

import com.example.marketgo.data1.remote.MarketApiService
import com.example.marketgo.data1.remote.toProduct
import com.example.marketgo.model.Product

interface ProductsRepository {
    suspend fun getProducts(): List<Product>
}

class NetworkProductsRepository(
    private val apiService: MarketApiService
) : ProductsRepository {

    override suspend fun getProducts(): List<Product> =
        apiService.getGroceries()
            .products
            .map { it.toProduct() }
}