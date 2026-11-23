package com.example.marketgo.data1.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MarketApiService {

    @GET("products/category/groceries")
    suspend fun getGroceries(
        @Query("limit") limit: Int = 100
    ): ProductsResponse
}