package com.example.marketgo.data1.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders ORDER BY id ASC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert
    suspend fun insert(order: OrderEntity)
}