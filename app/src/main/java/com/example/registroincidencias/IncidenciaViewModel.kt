package com.example.registroincidencias

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Modelo simple de datos de una incidencia. */
/**
 * Contenedor del estado de la pantalla de registro.
 *
 * Guarda los datos que el usuario va capturando (titulo, descripcion y
 * prioridad), la lista persistida de incidencias y el titulo
 * del ultimo reporte preparado. Al vivir en un ViewModel, este estado
 * sobrevive a los cambios de configuracion (por ejemplo una rotacion),
 * donde la Activity se destruye y se vuelve a crear.
 *
 * Lo que NO vive aqui es el estado puramente visual: los mensajes de error
 * de los campos, el resaltado de las tarjetas o el scroll. Eso pertenece a
 * la UI y se reconstruye a partir de los datos de este ViewModel.
 */
class IncidenciaViewModel(application: Application) : AndroidViewModel(application) {

    private val incidenciaDao = AppDatabase.obtener(application).incidenciaDao()

    /** Formato de hora usado para marcar cada incidencia. */
    private val formatoHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    /** Texto actual del campo de titulo. */
    var titulo: String = ""
        private set

    /** Texto actual del campo de descripcion. */
    var descripcion: String = ""
        private set

    /** Prioridad elegida con las tarjetas, o null si aun no se elige ninguna. */
    var prioridadSeleccionada: String? = null
        private set

    /** Titulo del ultimo reporte preparado, o null si todavia no hay ninguno. */
    var tituloUltimoReporte: String? = null
        private set

    /** Lista recuperada continuamente de Room y conservada entre ejecuciones. */
    val incidencias: StateFlow<List<Incidencia>> = incidenciaDao.listar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // --- Eventos de la UI que modifican el estado ---

    fun actualizarTitulo(valor: String) {
        titulo = valor
    }

    fun actualizarDescripcion(valor: String) {
        descripcion = valor
    }

    fun seleccionarPrioridad(valor: String) {
        prioridadSeleccionada = valor
    }

    /**
     * Inserta una incidencia con los datos actuales y avisa el resultado.
     * Si el guardado funciona, limpia los campos de texto.
     */
    fun registrarIncidencia(onResultado: (Boolean) -> Unit) {
        val tituloLimpio = titulo.trim()
        val descripcionLimpia = descripcion.trim()
        val prioridad = prioridadSeleccionada

        if (tituloLimpio.isEmpty() || descripcionLimpia.isEmpty() || prioridad == null) {
            onResultado(false)
            return
        }

        val incidencia = Incidencia(
            titulo = tituloLimpio,
            descripcion = descripcionLimpia,
            prioridad = prioridad,
            marcaTiempo = formatoHora.format(Date())
        )

        viewModelScope.launch {
            runCatching { incidenciaDao.insertar(incidencia) }
                .onSuccess {
                    tituloUltimoReporte = tituloLimpio
                    titulo = ""
                    descripcion = ""
                    onResultado(true)
                }
                .onFailure { onResultado(false) }
        }
    }

    /** Vacia el registro y devuelve el estado a su valor inicial. */
    fun limpiar() {
        viewModelScope.launch { incidenciaDao.eliminarTodas() }
        titulo = ""
        descripcion = ""
        prioridadSeleccionada = null
        tituloUltimoReporte = null
    }
}
