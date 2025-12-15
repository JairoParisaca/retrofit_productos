package com.jp.retrofit_productos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Ignore

@Entity(tableName = "productos_table")
data class ProductoR(
    @PrimaryKey
    val codmat: String,
    val descrip: String,
    val name: String,
    val precio: Double,
    val stock: Int,

    @Ignore val costo: Any? = null,
    @Ignore val utilidad: Any? = null,

    val estado: Int?,
    val oferta: Double?
    ){
    constructor(codmat: String, descrip: String, name: String, precio: Double, stock: Int, estado: Int?, oferta: Double?) :
            this(codmat, descrip, name, precio, stock, null, null, estado, oferta)
}