package com.jp.retrofit_productos.data

import com.jp.retrofit_productos.data.model.ProductoR
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.Query

interface RetrofitService {
    @GET("productos")
    suspend fun getProductos(): List<ProductoR>

    @POST("productos")
    suspend fun crearProducto(@Body producto: ProductoR): ProductoR

    @PUT("productos")
    suspend fun editarProducto(@Body producto: ProductoR): ProductoR

    @DELETE("productos")
    suspend fun eliminarProducto(@Query("codmat") codmat: String): ProductoR
}
object RetrofitServiceFactory {
    fun makeRetrofitService(): RetrofitService {
        return Retrofit.Builder()
            .baseUrl("http://192.168.88.82:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetrofitService::class.java)
    }
}