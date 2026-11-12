package com.example.registroincidencias

import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Modelo simple de datos de una incidencia. */
data class Incidencia(
    val titulo: String,
    val descripcion: String,
    val prioridad: String,
    val marcaTiempo: String
)

/**
 * Contenedor del estado de la pantalla de registro.
 *
 * Guarda los datos que el usuario va capturando (titulo, descripcion y
 * prioridad), la lista de incidencias registradas en la sesion y el titulo
 * del ultimo reporte preparado. Al vivir en un ViewModel, este estado
 * sobrevive a los cambios de configuracion (por ejemplo una rotacion),
 * donde la Activity se destruye y se vuelve a crear.
 *
 * Lo que NO vive aqui es el estado puramente visual: los mensajes de error
 * de los campos, el resaltado de las tarjetas o el scroll. Eso pertenece a
 * la UI y se reconstruye a partir de los datos de este ViewModel.
 */
class IncidenciaViewModel : ViewModel() {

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

    private val _incidencias = mutableListOf<Incidencia>()

    /** Lista de solo lectura con las incidencias registradas en la sesion. */
    val incidencias: List<Incidencia> get() = _incidencias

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
     * Registra una nueva incidencia con los datos actuales y limpia los
     * campos de texto. Devuelve la incidencia creada, o null si falta algun
     * dato obligatorio.
     */
    fun registrarIncidencia(): Incidencia? {
        val tituloLimpio = titulo.trim()
        val descripcionLimpia = descripcion.trim()
        val prioridad = prioridadSeleccionada

        if (tituloLimpio.isEmpty() || descripcionLimpia.isEmpty() || prioridad == null) {
            return null
        }

        val incidencia = Incidencia(
            titulo = tituloLimpio,
            descripcion = descripcionLimpia,
            prioridad = prioridad,
            marcaTiempo = formatoHora.format(Date())
        )

        _incidencias.add(incidencia)
        tituloUltimoReporte = tituloLimpio

        titulo = ""
        descripcion = ""

        return incidencia
    }

    /** Vacia el registro y devuelve el estado a su valor inicial. */
    fun limpiar() {
        _incidencias.clear()
        titulo = ""
        descripcion = ""
        prioridadSeleccionada = null
        tituloUltimoReporte = null
    }
}
