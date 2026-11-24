package com.example.marketgo.data1.remote.repository

import com.example.marketgo.data1.local.BasketDao
import com.example.marketgo.data1.local.toBasketEntity
import com.example.marketgo.data1.local.toBasketItem
import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface BasketRepository {
    fun getBasketStream(): Flow<List<BasketItem>>
    suspend fun addProduct(product: Product)
    suspend fun decreaseQuantity(productId: Int)
    suspend fun removeProduct(productId: Int)
    suspend fun clearBasket()
}

class OfflineBasketRepository(
    private val basketDao: BasketDao
) : BasketRepository {

    private val mutex = Mutex()

    override fun getBasketStream(): Flow<List<BasketItem>> =
        basketDao.getAllItems().map { rows -> rows.map { it.toBasketItem() } }

    override suspend fun addProduct(product: Product) = mutex.withLock {
        val existing = basketDao.getItem(product.id)
        if (existing == null) {
            basketDao.insert(product.toBasketEntity(quantity = 1))
        } else {
            basketDao.update(existing.copy(quantity = existing.quantity + 1))
        }
    }

    override suspend fun decreaseQuantity(productId: Int) = mutex.withLock {
        val existing = basketDao.getItem(productId)
        if (existing != null) {
            if (existing.quantity > 1) {
                basketDao.update(existing.copy(quantity = existing.quantity - 1))
            } else {
                basketDao.delete(existing)
            }
        }
    }

    override suspend fun removeProduct(productId: Int) = mutex.withLock {
        val existing = basketDao.getItem(productId)
        if (existing != null) {
            basketDao.delete(existing)
        }
    }

    override suspend fun clearBasket() = mutex.withLock {
        basketDao.clearAll()
    }
}