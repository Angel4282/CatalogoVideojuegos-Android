package com.example.catalogovideojuegos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Videojuego(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String
)



