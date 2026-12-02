# Registro de Incidencias

Aplicación Android nativa (Kotlin) para registrar incidencias técnicas de forma sencilla: título, descripción, prioridad (Baja/Media/Alta) elegida por interacción táctil, teclado contextual, retroalimentación inmediata, contador y listado en memoria durante la sesión.

## Stack técnico

- **Lenguaje:** Kotlin
- **UI:** Vistas XML (ViewBinding) + Material Components
- **Gradle:** 8.13 (wrapper incluido)
- **Android Gradle Plugin (AGP):** 8.13.2
- **Kotlin:** 1.9.24
- **compileSdk / targetSdk:** 34
- **minSdk:** 24

## Requisitos para ejecutarlo

- Android Studio (Ladybug/2024.2.1 o más reciente)
- JDK 17 o superior (se recomienda usar el JDK embebido de Android Studio)
- Android SDK Platform 34 y Build-Tools correspondientes instalados desde el SDK Manager
- Un emulador (AVD) con API 24 o superior

## Cómo ejecutarlo

1. Abrir la carpeta del proyecto en Android Studio (`File > Open`).
2. Esperar a que finalice el Gradle Sync (la primera vez descargará dependencias).
3. Seleccionar un emulador en la barra de dispositivos.
4. Presionar **Run ▶** (Shift+F10).

## Estructura del proyecto

```
app/
 └─ src/main/
     ├─ java/com/example/registroincidencias/MainActivity.kt
     ├─ res/layout/activity_main.xml
     └─ res/values/ (strings, colors, themes)
```

## Notas

- `local.properties` no se versiona (contiene la ruta local del SDK); Android Studio lo regenera automáticamente al abrir el proyecto.

## Historial de avances

### Semana 6 — Interfaz con estado

- Se agregó un segundo campo de entrada (**Título de la incidencia**) además del de descripción existente.
- Ambos campos se validan de forma independiente antes de registrar (título vacío y descripción vacía muestran su propio error).
- Se agregó un mensaje de retroalimentación inmediata (`txtMensaje`) que arranca en *"Aún no hay reporte creado"* y cambia a *"Reporte preparado: `<título>`"* apenas se presiona **Registrar incidencia**, usando variables de estado en Kotlin (`titulo`, `descripcion`) que se leen del `ViewBinding` y se reflejan al instante en la vista — el equivalente, en un proyecto basado en Vistas XML, a `remember { mutableStateOf(...) }` en Compose.
- El listado y el contador (funcionalidad ya existente) ahora muestran también el título de cada incidencia registrada.

### Semana 10 — Teclado contextual e interacción táctil

- El campo de título usa `imeOptions="actionNext"` para avanzar al campo de descripción, y el de descripción usa `imeOptions="actionDone"`, el cual dispara el registro directamente desde el teclado (`setOnEditorActionListener`).
- Se reemplazó el `Spinner` de prioridad por tres tarjetas (`MaterialCardView`) clicables — Baja / Media / Alta — como interacción táctil adicional a la acción principal, usando `setOnClickListener` (sin gestos personalizados).
- La tarjeta seleccionada se resalta con el color de la prioridad y un texto de retroalimentación (`txtPrioridadSeleccionada`) confirma la elección en tiempo real; si se intenta registrar sin elegir prioridad, se muestra un mensaje de error en el mismo lugar.

### Semana 11 — Lectura inicial del acelerómetro

- **Sensor probado:** acelerómetro (`Sensor.TYPE_ACCELEROMETER`), consumido con `SensorManager` y un `SensorEventListener` implementado en `MainActivity`.
- La tarjeta *"Sensor de movimiento"* muestra el estado del sensor, los valores X, Y, Z en m/s² y un mensaje interpretativo simple (*Dispositivo estable*, *Movimiento moderado* o *Movimiento fuerte detectado*), calculado a partir de la desviación de la magnitud respecto a la gravedad (≈ 9.81 m/s²).
- El listener se registra en `onResume()` y se libera en `onPause()` para no consumir batería con la pantalla fuera de vista.
- **Caso no disponible:** si el dispositivo no tiene acelerómetro, la app muestra un mensaje claro en lugar de la lectura.
- **Cómo se verificó:** ejecución en emulador de Android Studio usando *Extended controls → Virtual sensors* (Accelerometer) para variar X/Y/Z y observar el cambio de valores y mensaje; en dispositivo físico, moviendo el teléfono de forma moderada.
- **Limitaciones:** umbrales fijos y sin filtrado de ruido; es una integración inicial, no una app completa de sensores.

### Semana 12 — Tablero de diagnóstico del dispositivo

- La sección del sensor se amplió a **"Diagnóstico del dispositivo"**, que reporta tres recursos: **acelerómetro** (`TYPE_ACCELEROMETER`), **luz ambiental** (`TYPE_LIGHT`) y **proximidad** (`TYPE_PROXIMITY`).
- Cada recurso sigue el mismo flujo: se comprueba su disponibilidad con `getDefaultSensor()`, se muestra el valor crudo y se acompaña de una interpretación en lenguaje natural (*Movimiento fuerte detectado*, *Ambiente oscuro*, *Objeto cerca de la pantalla*, etc.) en lugar de números sin contexto.
- Si un sensor no existe en el dispositivo, su bloque muestra un mensaje explicando la limitación en vez de quedar vacío.
- **Control del ciclo:** los listeners se registran en `onResume()` y se liberan todos con `unregisterListener()` en `onPause()`, de modo que la app no escucha sensores con la pantalla fuera de vista.
- **Limitación del emulador:** los valores de acelerómetro y luz se simulan desde *Extended controls → Virtual sensors*; el sensor de proximidad suele reportar solo dos estados (cerca/lejos) y en emulador puede no estar presente, en cuyo caso se muestra el mensaje de no disponible.

### Semana 14 — Bitácora del ciclo de vida

- `MainActivity` quedó instrumentada con `Log.d` en `onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onDestroy` y además `onRestart`, que es el que aparece al volver desde segundo plano.
- Todos los mensajes usan la etiqueta **`TPIS1_LIFECYCLE`**, para filtrarlos en Logcat.
- Convención usada: en los callbacks de entrada (`onCreate`, `onRestart`, `onStart`, `onResume`) se registra **después** de `super`; en los de salida (`onPause`, `onStop`, `onDestroy`) se registra **antes** de `super`, de modo que el orden impreso refleje el orden real de la transición.
- Los callbacks de sensores (registro en `onResume`, liberación en `onPause`) se mantienen intactos: la instrumentación no cambia el comportamiento del proyecto.

### Semana 16 — Estado de pantalla con ViewModel

- Se agregó `IncidenciaViewModel`, un `ViewModel` sencillo que concentra el estado de la pantalla: `titulo`, `descripcion`, `prioridadSeleccionada`, la lista de `incidencias` y el título del último reporte preparado.
- Los eventos de la UI llaman a funciones del ViewModel: escribir (`doAfterTextChanged` → `actualizarTitulo` / `actualizarDescripcion`), tocar una tarjeta (`setOnClickListener` → `seleccionarPrioridad`), registrar (`registrarIncidencia`) y limpiar (`limpiar`).
- `MainActivity` ya no guarda esos datos: los lee del ViewModel y se limita a dibujarlos. En `onCreate` la pantalla se reconstruye a partir del estado del ViewModel.
- **Reparto del estado:** en el ViewModel vive el estado de la pantalla (lo que el usuario capturó y registró); en la UI quedan los mensajes de error de cada campo, el resaltado de las tarjetas y el scroll, que se recalculan a partir de ese estado.
- **Prueba de rotación:** al girar el dispositivo, `MainActivity` se destruye y se vuelve a crear (ver la bitácora de Semana 14), pero el ViewModel sobrevive al cambio de configuración, por lo que el contador, el listado y la prioridad elegida siguen ahí. Antes de este cambio esos datos se perdían.
- **Nuevas dependencias:** `androidx.lifecycle:lifecycle-viewmodel-ktx` 2.8.7 y `androidx.activity:activity-ktx` 1.9.3 (declaradas en `gradle/libs.versions.toml`).

### Semana 18 — Persistencia local con Room

- La entidad `Incidencia` guarda id autogenerado, título, descripción, prioridad y marca de tiempo en SQLite mediante Room 2.6.1, compatible con Kotlin 1.9.24.
- `IncidenciaDao` inserta en una corrutina y publica el listado como `Flow`; `AppDatabase` crea una única instancia con el contexto de aplicación.
- `IncidenciaViewModel` coordina la inserción con `viewModelScope` y expone el flujo como `StateFlow`. `MainActivity` lo observa con el ciclo de vida para actualizar el contador y la lista.
- Se exporta el esquema en `app/schemas/com.example.registroincidencias.AppDatabase/1.json` para conservar la definición de la base.
- **Verificación:** `gradlew.bat assembleDebug` completó correctamente. En el AVD Pixel 8 Pro se guardó “Corte_de_red”, se forzó la detención, se reabrió la app y el contador/listado recuperó la incidencia.
- **Evidencias:** capturas reales y conclusión de 80–120 palabras en [`docs/evidencias/Evidencias_Semana_18.docx`](docs/evidencias/Evidencias_Semana_18.docx).

