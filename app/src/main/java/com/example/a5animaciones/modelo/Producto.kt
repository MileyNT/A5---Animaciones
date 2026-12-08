package com.example.a5animaciones.modelo

/**
 * Producto del catálogo de la tiendita.
 *
 * @param id Identificador único (sirve como key en las listas lazy).
 * @param nombre Nombre del producto.
 * @param precio Precio en pesos mexicanos.
 * @param descripcion Descripción corta del producto.
 * @param destacado Si es true aparece también en la fila de destacados.
 */
data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String,
    val destacado: Boolean = false
)

/** Formatea el precio como moneda mexicana, por ejemplo "$24.50". */
fun Producto.precioFormateado(): String = "$%.2f".format(precio)

/** Catálogo inicial de la tiendita: 10 productos, 4 de ellos destacados. */
val productosIniciales = listOf(
    Producto(
        id = 1,
        nombre = "Pan dulce",
        precio = 12.00,
        descripcion = "Concha, cuernito y oreja recién horneados cada mañana.",
        destacado = true
    ),
    Producto(
        id = 2,
        nombre = "Tortillas de maíz",
        precio = 24.50,
        descripcion = "Kilo de tortillas calientitas, hechas a mano.",
        destacado = true
    ),
    Producto(
        id = 3,
        nombre = "Leche entera 1 L",
        precio = 28.00,
        descripcion = "Leche fresca pasteurizada, ideal para el desayuno."
    ),
    Producto(
        id = 4,
        nombre = "Huevos (docena)",
        precio = 42.00,
        descripcion = "Huevos frescos de rancho, tamaño grande.",
        destacado = true
    ),
    Producto(
        id = 5,
        nombre = "Café molido 500 g",
        precio = 89.00,
        descripcion = "Café de altura de Veracruz, tostado medio."
    ),
    Producto(
        id = 6,
        nombre = "Azúcar estándar 1 kg",
        precio = 32.50,
        descripcion = "Azúcar refinada para endulzar café, atole y postres."
    ),
    Producto(
        id = 7,
        nombre = "Aceite vegetal 1 L",
        precio = 54.00,
        descripcion = "Aceite para cocinar, ideal para freír y guisar.",
        destacado = true
    ),
    Producto(
        id = 8,
        nombre = "Arroz blanco 1 kg",
        precio = 29.00,
        descripcion = "Arroz de grano largo, rinde mucho y no se bate."
    ),
    Producto(
        id = 9,
        nombre = "Frijol bayo 1 kg",
        precio = 38.00,
        descripcion = "Frijol limpio, se cuece rápido y queda caldoso."
    ),
    Producto(
        id = 10,
        nombre = "Refresco de cola 600 ml",
        precio = 18.00,
        descripcion = "Refresco bien frío para acompañar la comida."
    )
)
