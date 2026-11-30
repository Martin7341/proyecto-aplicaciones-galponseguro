package com.example.galponseguro.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.galponseguro.data.model.Alerta
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(alerta: Alerta)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(alertas: List<Alerta>)

    @Query("SELECT * FROM alertas ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<Alerta>>

    /** Borra de la caché las alertas que ya no existen en el servidor. */
    @Query("DELETE FROM alertas WHERE id NOT IN (:ids)")
    suspend fun eliminarNoIncluidas(ids: List<Long>)

    @Delete
    suspend fun eliminar(alerta: Alerta)
}
