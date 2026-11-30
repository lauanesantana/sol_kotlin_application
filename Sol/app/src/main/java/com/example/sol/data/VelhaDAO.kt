package com.example.sol.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VelhaDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(velha: Velha)

    @Query("select * from velha where idUsuario = :idUsuario")
    suspend fun buscar(idUsuario: Int): Velha?

    @Query("delete from velha where idUsuario = :idUsuario")
    suspend fun excluir(idUsuario: Int)
}
