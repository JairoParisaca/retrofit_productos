package com.jp.retrofit_productos.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jp.retrofit_productos.data.model.ProductoR

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos_table")
    suspend fun getAllProductos(): List<ProductoR>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(productos: List<ProductoR>)
    @Query("DELETE FROM productos_table")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(producto: ProductoR)

    @Update
    suspend fun update(producto: ProductoR)

    @Delete
    suspend fun delete(producto: ProductoR)
}