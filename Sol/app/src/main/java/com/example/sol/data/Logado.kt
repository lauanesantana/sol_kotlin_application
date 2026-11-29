package com.example.sol.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "logado")

data class Logado(
    @PrimaryKey
    val id: Int = 1,
    val idUsuario: Int
)