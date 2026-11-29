package com.example.sol.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LogadoDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun entrar(logado: Logado)

    @Query("select * from logado limit 1")
    suspend fun buscar(): Logado?

    @Query("delete from logado")
    suspend fun sair()
}