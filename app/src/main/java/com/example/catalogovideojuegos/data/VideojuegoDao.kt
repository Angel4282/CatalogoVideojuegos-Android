package com.example.catalogovideojuegos.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VideojuegoDao {
    @Query("SELECT * FROM Videojuego")
    fun obtenerTodos(): Flow<List<Videojuego>>

    @Insert
    suspend fun insertar(videojuego: Videojuego)

    @Update
    suspend fun actualizar(videojuego: Videojuego)

    @Delete
    suspend fun eliminar(videojuego: Videojuego)
}



