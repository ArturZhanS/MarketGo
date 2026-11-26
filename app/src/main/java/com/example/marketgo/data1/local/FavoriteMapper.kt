package com.example.marketgo.data1.local

import com.example.marketgo.model.Product

fun FavoriteEntity.toProduct(): Product = Product(
    id = productId,
    name = name,
    price = price,
    categoryId = categoryId,
    emoji = emoji,
    imageUrl = imageUrl
)

fun Product.toFavoriteEntity(): FavoriteEntity = FavoriteEntity(
    productId = id,
    name = name,
    price = price,
    categoryId = categoryId,
    emoji = emoji,
    imageUrl = imageUrl
)