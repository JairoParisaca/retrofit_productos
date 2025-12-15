package com.jp.retrofit_productos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jp.retrofit_productos.data.AppDatabase
import com.jp.retrofit_productos.data.model.ProductoR
import com.jp.retrofit_productos.ui.theme.Retrofit_productosTheme
import com.jp.retrofit_productos.viewmodel.ProductosViewModel
import androidx.compose.material.icons.filled.Refresh

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.productoDao()

        setContent {
            Retrofit_productosTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProductosScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel(
                            factory = object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return ProductosViewModel(dao) as T
                                }
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ProductosScreen(modifier: Modifier = Modifier, viewModel: ProductosViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    var productoAEditar by remember { mutableStateOf<ProductoR?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                productoAEditar = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Column(modifier = modifier.padding(padding).padding(10.dp)) {

            // --- CABECERA CON BOTÓN DE RECARGAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween, // Separa los elementos
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Inventario",
                    style = MaterialTheme.typography.headlineMedium
                )

                // Botón de Recargar
                IconButton(onClick = { viewModel.sincronizarConNube() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh, // Necesitas importar Icons.Default.Refresh
                        contentDescription = "Sincronizar con Nube"
                    )
                }
            }

            // --- BUSCADOR ---
            OutlinedTextField(
                value = viewModel.textoBusqueda,
                onValueChange = { viewModel.onBusquedaChange(it) },
                label = { Text("Buscar producto...") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            // ----------------

            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (viewModel.errorMessage.isNotEmpty()) {
                Text(viewModel.errorMessage, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            }

            LazyColumn {
                items(viewModel.listaProductos) { item ->
                    FilaProductoIntera(
                        item = item,
                        onEditClick = {
                            productoAEditar = item
                            showDialog = true
                        },
                        onDeleteClick = { viewModel.eliminarProducto(item) }
                    )
                }
            }
        }

        if (showDialog) {
            ProductoDialog(
                producto = productoAEditar,
                onDismiss = { showDialog = false },
                onConfirm = { nuevoItem ->
                    if (productoAEditar == null) {
                        viewModel.agregarProducto(nuevoItem)
                    } else {
                        viewModel.editarProducto(nuevoItem)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun FilaProductoIntera(item: ProductoR, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, Color.LightGray, shape = MaterialTheme.shapes.small)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "ID: ${item.codmat}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }

        Text(text = "${item.precio} Bs", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 8.dp))

        IconButton(onClick = onEditClick) {
            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onDeleteClick) {
            Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun ProductoDialog(producto: ProductoR?, onDismiss: () -> Unit, onConfirm: (ProductoR) -> Unit) {
    var codmat by remember { mutableStateOf(producto?.codmat ?: "") }
    var name by remember { mutableStateOf(producto?.name ?: "") }
    var precio by remember { mutableStateOf(producto?.precio?.toString() ?: "") }
    var stock by remember { mutableStateOf(producto?.stock?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (producto == null) "Nuevo Producto" else "Editar Producto") },
        text = {
            Column {
                OutlinedTextField(
                    value = codmat,
                    onValueChange = { codmat = it },
                    label = { Text("Código (Único)") },
                    enabled = producto == null // Solo editable si es nuevo
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio") })
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val item = ProductoR(
                    codmat = codmat,
                    name = name,
                    precio = precio.toDoubleOrNull() ?: 0.0,
                    stock = stock.toIntOrNull() ?: 0,
                    descrip = producto?.descrip ?: "",
                    estado = 1, oferta = 0.0, costo = null, utilidad = null
                )
                onConfirm(item)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}