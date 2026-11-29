package com.example.sol.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface UsuarioDAO {

    @Insert
    suspend fun insert(usuario: Usuario): Long

    @Query("select * from usuarios where email = :email and senha = :senha")
    suspend fun login(email: String, senha: String): Usuario?

    @Query("select * from usuarios where email = :email")
    suspend fun buscaPorEmail(email: String): Usuario?

    @Query("select * from usuarios where id = :id")
    suspend fun buscaPorId(id: Int): Usuario?

    @Update
    suspend fun update(usuario: Usuario)

    @Delete
    suspend fun delete(usuario: Usuario)
}