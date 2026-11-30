package com.example.sol.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MemoriaDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(memoria: Memoria)

    @Query("select * from memoria where idUsuario = :idUsuario")
    suspend fun buscar(idUsuario: Int): Memoria?

    @Query("delete from memoria where idUsuario = :idUsuario")
    suspend fun excluir(idUsuario: Int)
}
