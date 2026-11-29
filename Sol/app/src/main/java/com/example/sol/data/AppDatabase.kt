package com.example.sol.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Usuario::class, Logado::class, Memoria::class, Sequencia::class, Velha::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDAO(): UsuarioDAO
    abstract fun logadoDAO(): LogadoDAO
    abstract fun memoriaDAO(): MemoriaDAO
    abstract fun sequenciaDAO(): SequenciaDAO
    abstract fun velhaDAO(): VelhaDAO

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "sol_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}