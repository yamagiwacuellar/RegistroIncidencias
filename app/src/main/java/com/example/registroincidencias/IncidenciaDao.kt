package com.example.registroincidencias

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    @Query("SELECT * FROM incidencias ORDER BY id DESC")
    fun listar(): Flow<List<Incidencia>>

    @Query("DELETE FROM incidencias")
    suspend fun eliminarTodas()
}
