# A5 — Animaciones: Tiendita Animada

**Materia:** Programación para Dispositivos Móviles · CUVALLES, UdeG
**Profesor:** Jorge Ernesto Castillo Rizo
**Alumna:** Emily Nohemi Ramirez Ojeda

App del catálogo de la tiendita "La Esquina", hecha con Jetpack Compose
y Material 3. Es la continuación de la A4 (LazyRow y LazyColumn): sobre
el mismo catálogo se añadieron las animaciones que pide la consigna de
la A5 (Moodle id 452309).

- **LazyRow horizontal** con los productos destacados (4 de inicio).
- **LazyColumn vertical** con el catálogo completo (10 productos de inicio:
  pan dulce, tortillas, leche, huevos, café, azúcar, aceite, arroz,
  frijol y refresco), cada uno en una Card con nombre, precio y descripción.
- **Lista dinámica:** el botón flotante (+) abre un diálogo para agregar
  un producto nuevo (nombre, precio, descripción y si es destacado); la
  lista se actualiza sola al agregarlo. Cada tarjeta tiene un botón de
  papelera para eliminar el producto.

## Animaciones (consigna A5)

1. **Mostrar/ocultar texto en la Card — `AnimatedVisibility`.**
   Cada tarjeta del catálogo tiene un botón "Ver más"/"Ver menos" que
   muestra u oculta su descripción con una animación de fade + expansión
   vertical (`fadeIn() + expandVertically()` al aparecer,
   `fadeOut() + shrinkVertically()` al desaparecer).
   Implementada en `TarjetaProducto` (`ui/CatalogoScreen.kt`).

2. **Cambiar de color el elemento seleccionado — `animateColorAsState`.**
   Al tocar una tarjeta queda seleccionada: su color de fondo cambia de
   forma animada (con `spring`) del color normal (`surface`) al color de
   seleccionado (`secondaryContainer`), aparece un icono de check y la
   elevación sube. Tocar la tarjeta de nuevo la deselecciona.
   Implementada en `TarjetaProducto` (`ui/CatalogoScreen.kt`); el id del
   producto seleccionado vive en `PantallaCatalogo`.

3. **Animación extra — `animateContentSize` + entrada con `spring`.**
   - La tarjeta crece y se encoge suavemente al expandir/colapsar la
     descripción, gracias a `Modifier.animateContentSize()` en la Card.
   - Un producto recién agregado con el botón (+) entra a la lista con
     una animación de resorte: `AnimatedVisibility` con
     `fadeIn(spring(...)) + expandVertically(spring(...))`, y su tarjeta
     aparece ya expandida, con la descripción visible.
   Implementadas en `PantallaCatalogo` y `TarjetaProducto`
   (`ui/CatalogoScreen.kt`).

## Estructura del código

- `app/src/main/java/com/example/a5animaciones/MainActivity.kt` —
  actividad principal (Scaffold y tema).
- `app/src/main/java/com/example/a5animaciones/modelo/Producto.kt` —
  modelo `Producto` y el catálogo inicial de 10 productos.
- `app/src/main/java/com/example/a5animaciones/ui/CatalogoScreen.kt` —
  pantalla del catálogo, tarjetas con animaciones y diálogo para
  agregar productos.
- `app/src/main/java/com/example/a5animaciones/ui/theme/` — tema
  Material 3 (colores, tipografía).
- `app/src/test/java/com/example/a5animaciones/CapturasA5Test.kt` —
  pruebas de captura con Robolectric que generan las 4 imágenes de la
  entrega (ver abajo).

## Capturas de pantalla

Las capturas se generan con pruebas Robolectric (render real de la app
en la JVM, sin emulador), siguiendo el mismo patrón que el proyecto
Nixstry. Se corren con:

```bash
bash ~/workspace/moviles/nixstry-run/run-gradle.sh ~/workspace/moviles/repos/A5---Animaciones testDebugUnitTest --tests "com.example.a5animaciones.CapturasA5Test"
```

Las 4 imágenes quedan en `~/workspace/moviles/a5-animaciones-capturas/`:

| Archivo | Escenario |
| --- | --- |
| `a5-lista-texto-visible.png` | Lista con la descripción visible en una Card (tras pulsar "Ver más") |
| `a5-texto-oculto.png` | Texto oculto tras pulsar "Ver menos" |
| `a5-elemento-seleccionado.png` | Tarjeta seleccionada con su color de fondo cambiado |
| `a5-animacion-extra.png` | Producto recién agregado (entrada con resorte, tarjeta expandida) |

## Repositorio

URL del proyecto en GitHub (para subir): https://github.com/MileyNT/A5---Animaciones

## Cómo abrirlo y correrlo

1. En Android Studio: **File → Open** y elige esta carpeta.
2. Espera a que termine el **Sync de Gradle**.
3. Corre la app con **Run** (emulador o dispositivo físico).

Versiones usadas: AGP 8.2.2, Kotlin 1.9.24, Compose BOM 2024.09.00,
compileSdk 34, minSdk 24, Java 17. Pruebas: Robolectric 4.13,
androidx.test:core 1.6.1, Compose ui-test-junit4.
