package com.example.a5animaciones.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a5animaciones.modelo.Producto
import com.example.a5animaciones.modelo.precioFormateado
import com.example.a5animaciones.modelo.productosIniciales

/**
 * Pantalla principal de la tiendita "La Esquina" (ahora "Tiendita Animada").
 *
 * Muestra:
 *  1. Una LazyRow horizontal con los productos destacados.
 *  2. Una LazyColumn vertical con el catálogo completo.
 *  3. Un botón flotante para agregar un producto nuevo de forma
 *     dinámica (diálogo con nombre, precio y descripción); cada
 *     tarjeta del catálogo tiene un botón para eliminarla.
 *
 * La lista vive en un [mutableStateListOf]: al agregar o quitar un
 * producto, Compose recompone la lista y la pantalla se actualiza sola.
 *
 * A5 — Animaciones (sobre la base de A4):
 *  (a) Cada Card tiene un botón "Ver más"/"Ver menos" que muestra u
 *      oculta la descripción con [AnimatedVisibility].
 *  (b) Al tocar una Card queda seleccionada y su color de fondo cambia
 *      con una transición animada ([animateColorAsState]).
 *  (c) Extra: la Card crece y se encoge con [animateContentSize] al
 *      expandir/colapsar la descripción, y un producto recién agregado
 *      entra a la lista con una animación de resorte (fade + expand con
 *      [spring]) y su descripción ya visible.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(
    // Lista inicial del catálogo (por defecto, el catálogo de la
    // tiendita) y, opcionalmente, el id de un producto que entra con
    // la animación de recién agregado. Los parámetros solo existen
    // para poder probar/previsualizar la pantalla con otro catálogo;
    // la app siempre llama a PantallaCatalogo() sin argumentos.
    listaInicial: List<Producto> = productosIniciales,
    idRecienAgregadoInicial: Int? = null
) {
    // Estado de la lista: empieza con el catálogo inicial y cambia
    // cuando el usuario agrega o elimina productos.
    val productos = remember { mutableStateListOf(*listaInicial.toTypedArray()) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    // Id del producto seleccionado (null = ninguno). Vive aquí para que
    // la selección sobreviva a las recomposiciones de la lista.
    var idSeleccionado by remember { mutableStateOf<Int?>(null) }
    // Id del último producto agregado, para animar su entrada.
    var idRecienAgregado by remember { mutableStateOf<Int?>(idRecienAgregadoInicial) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tiendita Animada") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar producto"
                )
            }
        }
    ) { paddingInterno ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Encabezado
            item {
                Text(
                    text = "Catálogo de productos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Todo para tu despensa, al mejor precio. Toca una tarjeta para seleccionarla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Productos destacados (LazyRow horizontal)
            item {
                Text(
                    text = "Destacados",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = productos.filter { it.destacado },
                        key = { it.id }
                    ) { producto ->
                        TarjetaDestacado(producto)
                    }
                }
            }

            // 2. Catálogo completo (LazyColumn vertical)
            item {
                Text(
                    text = "Catálogo completo (${productos.size} productos)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(
                items = productos,
                key = { it.id }
            ) { producto ->
                val seleccionado = producto.id == idSeleccionado
                val recienAgregado = producto.id == idRecienAgregado
                // Animación extra: el producto recién agregado entra a la
                // lista con un fade + expansión de resorte.
                if (recienAgregado) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        ) + expandVertically(
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    ) {
                        TarjetaProducto(
                            producto = producto,
                            seleccionado = seleccionado,
                            descripcionVisibleInicial = true,
                            onSeleccionar = {
                                idSeleccionado =
                                    if (seleccionado) null else producto.id
                            },
                            onEliminar = {
                                productos.remove(producto)
                                if (idSeleccionado == producto.id) idSeleccionado = null
                            }
                        )
                    }
                } else {
                    TarjetaProducto(
                        producto = producto,
                        seleccionado = seleccionado,
                        descripcionVisibleInicial = false,
                        onSeleccionar = {
                            idSeleccionado =
                                if (seleccionado) null else producto.id
                        },
                        onEliminar = {
                            productos.remove(producto)
                            if (idSeleccionado == producto.id) idSeleccionado = null
                        }
                    )
                }
            }

            // Mensaje cuando el catálogo queda vacío
            if (productos.isEmpty()) {
                item {
                    Text(
                        text = "No hay productos. ¡Agrega el primero con el botón +!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Diálogo para agregar un producto nuevo
    if (mostrarDialogo) {
        DialogoAgregarProducto(
            onCancelar = { mostrarDialogo = false },
            onAgregar = { nombre, precio, descripcion, destacado ->
                val nuevoId = (productos.maxOfOrNull { it.id } ?: 0) + 1
                productos.add(
                    Producto(
                        id = nuevoId,
                        nombre = nombre,
                        precio = precio,
                        descripcion = descripcion,
                        destacado = destacado
                    )
                )
                // El producto nuevo entra con animación y queda marcado.
                idRecienAgregado = nuevoId
                mostrarDialogo = false
            }
        )
    }
}

/** Tarjeta compacta para la fila horizontal de destacados. */
@Composable
fun TarjetaDestacado(producto: Producto) {
    Card(
        modifier = Modifier.width(180.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Producto destacado",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = producto.descripcion,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = producto.precioFormateado(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Tarjeta de un producto del catálogo, con botón para eliminarlo.
 *
 * A5 — Animaciones de la tarjeta:
 *  (a) El botón "Ver más"/"Ver menos" muestra u oculta la descripción
 *      con [AnimatedVisibility] (fade + expansión vertical).
 *  (b) Al tocar la tarjeta queda seleccionada: el color de fondo cambia
 *      con una transición animada ([animateColorAsState]) y aparece el
 *      icono de check. Tocar de nuevo la deselecciona.
 *  (c) La tarjeta crece y se encoge suavemente al expandir/colapsar la
 *      descripción gracias a [animateContentSize].
 */
@Composable
fun TarjetaProducto(
    producto: Producto,
    seleccionado: Boolean,
    descripcionVisibleInicial: Boolean,
    onSeleccionar: () -> Unit,
    onEliminar: () -> Unit
) {
    // (a) Estado del texto: visible u oculto.
    var mostrarDescripcion by remember { mutableStateOf(descripcionVisibleInicial) }

    // (b) Color de fondo animado según la selección (transición suave
    // con resorte entre el color normal y el de seleccionado).
    val colorFondo by animateColorAsState(
        targetValue = if (seleccionado) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "colorSeleccion"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            // (c) La tarjeta cambia de tamaño con animación al mostrar u
            // ocultar la descripción.
            .animateContentSize()
            .testTag("tarjeta_${producto.id}")
            .clickable(onClick = onSeleccionar),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (seleccionado) 6.dp else 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = producto.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (seleccionado) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Producto seleccionado",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    Text(
                        text = producto.precioFormateado(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar ${producto.nombre}"
                    )
                }
            }

            // (a) Descripción que aparece y desaparece con animación.
            AnimatedVisibility(
                visible = mostrarDescripcion,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // (a) Botón para mostrar/ocultar el texto de la tarjeta.
            TextButton(
                onClick = { mostrarDescripcion = !mostrarDescripcion }
            ) {
                Icon(
                    imageVector = if (mostrarDescripcion) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null
                )
                Text(if (mostrarDescripcion) "Ver menos" else "Ver más")
            }
        }
    }
}

/**
 * Diálogo con los campos para agregar un producto nuevo.
 * El botón "Agregar" solo se habilita cuando el nombre no está vacío
 * y el precio es un número mayor que cero.
 */
@Composable
fun DialogoAgregarProducto(
    onCancelar: () -> Unit,
    onAgregar: (nombre: String, precio: Double, descripcion: String, destacado: Boolean) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var precioTexto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var destacado by remember { mutableStateOf(false) }

    val precio = precioTexto.toDoubleOrNull()
    val datosValidos = nombre.isNotBlank() && precio != null && precio > 0.0

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Agregar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    placeholder = { Text("Ej. Pan dulce") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = precioTexto,
                    onValueChange = { precioTexto = it },
                    label = { Text("Precio (MXN)") },
                    placeholder = { Text("Ej. 25.50") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Ej. Recién horneado") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = destacado,
                        onCheckedChange = { destacado = it }
                    )
                    Text("Producto destacado")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = datosValidos,
                onClick = {
                    onAgregar(
                        nombre.trim(),
                        precio ?: 0.0,
                        descripcion.trim().ifBlank { "Sin descripción." },
                        destacado
                    )
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
