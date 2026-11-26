package com.example.marketgo.data1.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BasketEntity::class, FavoriteEntity::class, OrderEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MarketDatabase : RoomDatabase() {

    abstract fun basketDao(): BasketDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var Instance: MarketDatabase? = null

        fun getDatabase(context: Context): MarketDatabase =
            Instance ?: synchronized(this) {
                Room.databaseBuilder(context, MarketDatabase::class.java, "market_database")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
    }
}