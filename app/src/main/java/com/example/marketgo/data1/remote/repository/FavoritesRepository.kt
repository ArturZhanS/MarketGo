package com.example.marketgo.data1.remote.repository

import com.example.marketgo.data1.local.FavoriteDao
import com.example.marketgo.data1.local.toFavoriteEntity
import com.example.marketgo.data1.local.toProduct
import com.example.marketgo.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface FavoritesRepository {
    fun getFavoritesStream(): Flow<List<Product>>
    suspend fun addFavorite(product: Product)
    suspend fun removeFavorite(productId: Int)
}

class OfflineFavoritesRepository(
    private val favoriteDao: FavoriteDao
) : FavoritesRepository {

    override fun getFavoritesStream(): Flow<List<Product>> =
        favoriteDao.getAllFavorites().map { rows -> rows.map { it.toProduct() } }

    override suspend fun addFavorite(product: Product) =
        favoriteDao.insert(product.toFavoriteEntity())

    override suspend fun removeFavorite(productId: Int) =
        favoriteDao.deleteById(productId)
}