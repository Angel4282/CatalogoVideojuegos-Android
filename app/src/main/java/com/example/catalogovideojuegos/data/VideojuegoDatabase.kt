package com.example.catalogovideojuegos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Videojuego::class],
    version = 1
)
abstract class VideojuegoDatabase : RoomDatabase() {

    abstract fun videojuegoDao(): VideojuegoDao

    companion object {
        @Volatile
        private var INSTANCE: VideojuegoDatabase? = null

        fun getDatabase(context: Context): VideojuegoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VideojuegoDatabase::class.java,
                    "videojuegos_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

