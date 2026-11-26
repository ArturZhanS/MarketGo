package com.example.marketgo.data1.remote.repository

import com.example.marketgo.data1.local.OrderDao
import com.example.marketgo.data1.local.toOrder
import com.example.marketgo.data1.local.toOrderEntity
import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface OrdersRepository {
    fun getOrdersStream(): Flow<List<Order>>
    suspend fun placeOrder(items: List<BasketItem>)
}

class OfflineOrdersRepository(
    private val orderDao: OrderDao
) : OrdersRepository {

    override fun getOrdersStream(): Flow<List<Order>> =
        orderDao.getAllOrders().map { rows -> rows.map { it.toOrder() } }

    override suspend fun placeOrder(items: List<BasketItem>) =
        orderDao.insert(items.toOrderEntity(createdAt = System.currentTimeMillis()))
}