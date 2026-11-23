package com.example.marketgo

import com.example.marketgo.data1.remote.MarketApi
import com.example.marketgo.data1.remote.repository.NetworkProductsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductsRepositoryTest {

    @Test
    fun getProducts_returnsNonEmptyProductList() = runTest {
        val repository = NetworkProductsRepository(
            apiService = MarketApi.retrofitService
        )

        val products = repository.getProducts()

        assertTrue("Expected products list not to be empty", products.isNotEmpty())
        println("Loaded ${products.size} products: first = ${products.first().name}")
    }
}