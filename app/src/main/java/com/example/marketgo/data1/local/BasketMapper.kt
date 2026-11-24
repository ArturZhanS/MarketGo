package com.example.marketgo.data1.local

import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Product

fun BasketEntity.toBasketItem(): BasketItem = BasketItem(
    product = Product(
        id = productId,
        name = name,
        price = price,
        categoryId = categoryId,
        emoji = emoji,
        imageUrl = imageUrl
    ),
    quantity = quantity
)

fun Product.toBasketEntity(quantity: Int): BasketEntity = BasketEntity(
    productId = id,
    name = name,
    price = price,
    categoryId = categoryId,
    emoji = emoji,
    imageUrl = imageUrl,
    quantity = quantity
)