package com.example.a5animaciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.a5animaciones.ui.PantallaCatalogo
import com.example.a5animaciones.ui.theme.A5AnimacionesTheme

/**
 * A5 - Animaciones (sobre A4: LazyRow y LazyColumn)
 * Programación para Dispositivos Móviles
 * Universidad de Guadalajara - CUVALLES
 *
 * La app es el catálogo de la tiendita "La Esquina": una LazyRow
 * horizontal con los productos destacados y una LazyColumn vertical
 * con el catálogo completo. El usuario puede agregar productos nuevos
 * con el botón flotante (+) y eliminarlos con el botón de la papelera;
 * la lista se actualiza sola porque vive en un estado observable.
 *
 * Animaciones (A5):
 *  - Botón "Ver más"/"Ver menos" en cada Card que muestra u oculta la
 *    descripción con AnimatedVisibility.
 *  - Al tocar una Card queda seleccionada y su color de fondo cambia
 *    con animateColorAsState.
 *  - Extra: animateContentSize al expandir/colapsar la Card y entrada
 *    con animación de resorte (spring) del producto recién agregado.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A5AnimacionesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaCatalogo()
                }
            }
        }
    }
}
