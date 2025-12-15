package com.jp.retrofit_productos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jp.retrofit_productos.data.RetrofitServiceFactory
import com.jp.retrofit_productos.data.dao.ProductoDao
import com.jp.retrofit_productos.data.model.ProductoR
import kotlinx.coroutines.launch

class ProductosViewModel(private val productoDao: ProductoDao) : ViewModel() {

    // Lista completa (Base de datos pura)
    private var listaCompleta = listOf<ProductoR>()

    // Lista que se ve en pantalla (Puede estar filtrada por el buscador)
    var listaProductos by mutableStateOf<List<ProductoR>>(emptyList())
        private set

    var textoBusqueda by mutableStateOf("")
        private set

    var errorMessage by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false)
        private set

    init {
        // Al iniciar, cargamos local y luego intentamos sincronizar
        cargarDatosLocales()
        sincronizarConNube()
    }

    // Función 1: Solo carga de la base de datos (RÁPIDO y SEGURO)
    private fun cargarDatosLocales() {
        viewModelScope.launch {
            isLoading = true
            listaCompleta = productoDao.getAllProductos()
            filtrarLista(textoBusqueda) // Aplicamos el filtro si hay texto escrito
            isLoading = false
        }
    }

    // Lógica del BUSCADOR
    fun onBusquedaChange(nuevoTexto: String) {
        textoBusqueda = nuevoTexto
        filtrarLista(nuevoTexto)
    }

    private fun filtrarLista(query: String) {
        if (query.isEmpty()) {
            listaProductos = listaCompleta
        } else {
            listaProductos = listaCompleta.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.codmat.contains(query, ignoreCase = true)
            }
        }
    }

    // CRUD: Ahora solo tocan la BD local para que sea instantáneo
    fun agregarProducto(nuevoProducto: ProductoR) {
        viewModelScope.launch {
            try {
                productoDao.insert(nuevoProducto)
                cargarDatosLocales() // Recarga lo local inmediatamente
                errorMessage = ""
                // Aquí podrías enviar al servidor en segundo plano si quisieras
            } catch (e: Exception) {
                errorMessage = "Error al guardar: ${e.message}"
            }
        }
    }

    fun editarProducto(productoEditado: ProductoR) {
        viewModelScope.launch {
            try {
                productoDao.update(productoEditado)
                cargarDatosLocales()
            } catch (e: Exception) {
                errorMessage = "Error al editar: ${e.message}"
            }
        }
    }

    fun eliminarProducto(producto: ProductoR) {
        viewModelScope.launch {
            try {
                productoDao.delete(producto)
                cargarDatosLocales() // Al recargar solo local, el producto NO volverá a aparecer
            } catch (e: Exception) {
                errorMessage = "Error al eliminar: ${e.message}"
            }
        }
    }

    // Función para descargar del servidor MANUALMENTE
    fun sincronizarConNube() {
        viewModelScope.launch {
            isLoading = true // 1. Activamos carga
            try {
                val service = RetrofitServiceFactory.makeRetrofitService()
                val remoteData = service.getProductos()

                // 2. Guardamos en Room (Reemplaza lo viejo)
                productoDao.insertAll(remoteData)

                // 3. Recargamos la lista en pantalla
                cargarDatosLocales()
                errorMessage = ""
            } catch (e: Exception) {
                errorMessage = "Error al sincronizar: ${e.message}"
            } finally {
                isLoading = false // 4. Apagamos carga
            }
        }
    }
}