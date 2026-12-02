package com.example.registroincidencias

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Incidencia guardada localmente en la base de datos Room. */
@Entity(tableName = "incidencias")
data class Incidencia(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val descripcion: String,
    val prioridad: String,
    val marcaTiempo: String
)
