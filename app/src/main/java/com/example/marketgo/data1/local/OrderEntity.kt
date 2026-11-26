package com.example.marketgo.data1.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val createdAt: Long,
    val itemsJson: String
)

@Serializable
data class OrderItemRecord(
    val productId: Int,
    val name: String,
    val price: Int,
    val categoryId: Int,
    val emoji: String,
    val imageUrl: String? = null,
    val quantity: Int
)