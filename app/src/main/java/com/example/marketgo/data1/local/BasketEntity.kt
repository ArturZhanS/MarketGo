package com.example.marketgo.data1.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "basket")
data class BasketEntity(
    @PrimaryKey
    val productId: Int,
    val name: String,
    val price: Int,
    val categoryId: Int,
    val emoji: String,
    val imageUrl: String?,
    val quantity: Int
)