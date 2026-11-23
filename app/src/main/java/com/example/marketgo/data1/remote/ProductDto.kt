package com.example.marketgo.data1.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductsResponse(
    val products: List<ProductDto>
)

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val category: String? = null,
    @SerialName("thumbnail")
    val imageUrl: String? = null
)