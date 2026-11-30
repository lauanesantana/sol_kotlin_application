package com.example.sol.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CriancaDAO {

    @Insert
    suspend fun insert(crianca: Crianca): Long

    @Update
    suspend fun update(crianca: Crianca)

    @Delete
    suspend fun delete(crianca: Crianca)

    // só as crianças do responsável logado, em ordem alfabética
    @Query("select * from criancas where idUsuario = :idUsuario order by nome")
    suspend fun listar(idUsuario: Int): List<Crianca>

    @Query("select * from criancas where id = :id")
    suspend fun buscaPorId(id: Int): Crianca?

    // usado quando o responsável exclui a conta
    @Query("delete from criancas where idUsuario = :idUsuario")
    suspend fun excluirTodas(idUsuario: Int)
}
