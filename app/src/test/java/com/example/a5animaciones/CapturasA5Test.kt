// Capturas reales de A5 — Animaciones con Robolectric (modo gráfico
// nativo) y Compose Test.
//
// Render JVM REAL de la pantalla del catálogo, sin emulador ni
// dispositivo. Cada prueba compone PantallaCatalogo con
// createAndroidComposeRule<ComponentActivity> (una Activity vacía, como
// en las capturas de Nixstry/P1), interactúa con la UI (pulsar el
// botón "Ver más"/"Ver menos", tocar una tarjeta) y guarda la vista
// raíz dibujada en un Canvas como PNG.
//
// OJO: captureToImage() de Compose usa WindowCapture y en Robolectric
// se queda esperando un redibujado que nunca llega; dibujar la vista
// directamente en un Canvas sí funciona con el modo gráfico nativo.
// Tampoco se usa la ventana del AlertDialog de agregar producto: en
// Robolectric esa ventana deja el reloj en un estado no idle y
// cualquier espera se cuelga 60 s; el producto recién agregado se
// compone directamente con los parámetros de PantallaCatalogo, que es
// la misma UI real que ve el usuario al agregar un producto.
//
// Se corre con:
//   bash ~/workspace/moviles/nixstry-run/run-gradle.sh \
//     ~/workspace/moviles/repos/A5---Animaciones testDebugUnitTest \
//     --tests "com.example.a5animaciones.CapturasA5Test"
// Las capturas quedan en ~/workspace/moviles/a5-animaciones-capturas/
package com.example.a5animaciones

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.a5animaciones.modelo.Producto
import com.example.a5animaciones.modelo.productosIniciales
import com.example.a5animaciones.ui.PantallaCatalogo
import com.example.a5animaciones.ui.theme.A5AnimacionesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xhdpi")
class CapturasA5Test {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val outDir = File("/home/hatch/workspace/moviles/a5-animaciones-capturas")

    /** Compone la pantalla del catálogo (igual que MainActivity). */
    private fun mostrarCatalogo(
        listaInicial: List<Producto> = productosIniciales,
        idRecienAgregadoInicial: Int? = null
    ) {
        composeRule.setContent {
            A5AnimacionesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaCatalogo(
                        listaInicial = listaInicial,
                        idRecienAgregadoInicial = idRecienAgregadoInicial
                    )
                }
            }
        }
    }

    /** Guarda la vista raíz de la Activity dibujada en un Canvas como PNG.
     * No espera a idle: tras agregar un producto, la animación de resorte
     * de entrada (AnimatedVisibility + animateContentSize) mantiene el
     * reloj de Compose ocupado y waitForIdle nunca regresa en Robolectric;
     * avanzar el reloj un tiempo fijo basta para que la animación se vea
     * completa en la captura. */
    private fun guardar(nombre: String) {
        composeRule.mainClock.advanceTimeBy(1000)
        val activity = composeRule.activity
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        val root = content.getChildAt(0)
        var width = root.width
        var height = root.height
        if (width <= 0 || height <= 0) {
            // Ventana 360x640dp @ xhdpi = 720x1280 px
            width = 720
            height = 1280
            root.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            )
            root.layout(0, 0, width, height)
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)
        root.draw(canvas)
        outDir.mkdirs()
        FileOutputStream(File(outDir, nombre)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        println("CAPTURA_GUARDADA $nombre ${bitmap.width}x${bitmap.height}")
    }

    /** Avanza el reloj de Compose para que las animaciones se asienten. */
    private fun avanzarAnimaciones() {
        composeRule.mainClock.advanceTimeBy(5000)
    }

    /** (a) Lista con el texto/descripción visible en una Card. */
    @Test
    fun captura_lista_texto_visible() {
        mostrarCatalogo()
        // La descripción empieza oculta; se pulsa "Ver más" en la
        // primera tarjeta (Pan dulce) y la descripción aparece con
        // AnimatedVisibility + animateContentSize.
        composeRule.onAllNodesWithText("Ver más")[0].performClick()
        avanzarAnimaciones()
        guardar("a5-lista-texto-visible.png")
    }

    /** (b) Texto oculto tras pulsar el botón de mostrar/ocultar. */
    @Test
    fun captura_texto_oculto() {
        mostrarCatalogo()
        composeRule.onAllNodesWithText("Ver más")[0].performClick()
        avanzarAnimaciones()
        composeRule.onAllNodesWithText("Ver menos")[0].performClick()
        avanzarAnimaciones()
        guardar("a5-texto-oculto.png")
    }

    /** (c) Elemento seleccionado con su color cambiado. */
    @Test
    fun captura_elemento_seleccionado() {
        mostrarCatalogo()
        // Tocar la tarjeta la selecciona: el fondo cambia de color con
        // animateColorAsState y aparece el icono de check. Se usa el
        // testTag porque "Pan dulce" aparece dos veces en pantalla
        // (destacado y catálogo) y solo la tarjeta del catálogo es
        // seleccionable.
        composeRule.onNodeWithTag("tarjeta_1").performClick()
        avanzarAnimaciones()
        guardar("a5-elemento-seleccionado.png")
    }

    /** (d) La animación extra en acción: producto recién agregado.
     *
     * El producto se compone ya agregado y marcado como recién
     * agregado: su tarjeta entra con la animación de resorte (fade +
     * expand) y queda expandida con la descripción visible gracias a
     * animateContentSize. La lista es corta a propósito para que el
     * producto nuevo se vea sin necesidad de desplazar la lista.
     */
    @Test
    fun captura_animacion_extra() {
        val nuevo = Producto(
            id = 99,
            nombre = "Panqué de elote",
            precio = 35.0,
            descripcion = "Panqué casero de elote, recién horneado."
        )
        mostrarCatalogo(
            listaInicial = productosIniciales.take(1) + nuevo,
            idRecienAgregadoInicial = 99
        )
        avanzarAnimaciones()
        guardar("a5-animacion-extra.png")
    }
}
