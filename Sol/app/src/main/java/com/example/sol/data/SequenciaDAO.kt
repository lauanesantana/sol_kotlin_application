package com.example.sol.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SequenciaDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(sequencia: Sequencia)

    @Query("select * from sequencia where idUsuario = :idUsuario")
    suspend fun buscar(idUsuario: Int): Sequencia?

    @Query("delete from sequencia where idUsuario = :idUsuario")
    suspend fun excluir(idUsuario: Int)
}
