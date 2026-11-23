package com.example.marketgo.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MarketApiService {

    @GET("products/category/groceries")
    suspend fun getGroceries(
        @Query("limit") limit: Int = 100
    ): ProductsResponse
}