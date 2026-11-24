package com.example.marketgo.data1.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BasketEntity::class], version = 1, exportSchema = false)
abstract class MarketDatabase : RoomDatabase() {

    abstract fun basketDao(): BasketDao

    companion object {
        @Volatile
        private var Instance: MarketDatabase? = null

        fun getDatabase(context: Context): MarketDatabase =
            Instance ?: synchronized(this) {
                Room.databaseBuilder(context, MarketDatabase::class.java, "market_database")
                    .build()
                    .also { Instance = it }
            }
    }
}