package com.jp.retrofit_productos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.jp.retrofit_productos.data.dao.ProductoDao
import com.jp.retrofit_productos.data.model.ProductoR

@Database(entities = [ProductoR::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "productos_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
