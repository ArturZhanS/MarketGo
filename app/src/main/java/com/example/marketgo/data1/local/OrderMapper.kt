package com.example.marketgo.data1.local

import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Order
import com.example.marketgo.model.Product
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val recordsSerializer = ListSerializer(OrderItemRecord.serializer())

fun OrderEntity.toOrder(): Order = Order(
    id = id,
    items = Json.decodeFromString(recordsSerializer, itemsJson).map { it.toBasketItem() },
    createdAt = createdAt
)

fun List<BasketItem>.toOrderEntity(createdAt: Long): OrderEntity = OrderEntity(
    createdAt = createdAt,
    itemsJson = Json.encodeToString(recordsSerializer, map { it.toRecord() })
)

private fun BasketItem.toRecord() = OrderItemRecord(
    productId = product.id,
    name = product.name,
    price = product.price,
    categoryId = product.categoryId,
    emoji = product.emoji,
    imageUrl = product.imageUrl,
    quantity = quantity
)

private fun OrderItemRecord.toBasketItem() = BasketItem(
    product = Product(productId, name, price, categoryId, emoji, imageUrl),
    quantity = quantity
)