package com.example.marketgo.data1.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BasketDao {

    @Query("SELECT * FROM basket ORDER BY name ASC")
    fun getAllItems(): Flow<List<BasketEntity>>

    @Query("SELECT * FROM basket WHERE productId = :productId")
    suspend fun getItem(productId: Int): BasketEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: BasketEntity)

    @Update
    suspend fun update(item: BasketEntity)

    @Delete
    suspend fun delete(item: BasketEntity)

    @Query("DELETE FROM basket")
    suspend fun clearAll()
}