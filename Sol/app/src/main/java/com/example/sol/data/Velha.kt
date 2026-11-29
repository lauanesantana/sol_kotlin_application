package com.example.sol.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "velha")

data class Velha(
    @PrimaryKey
    val idUsuario: Int,
    val pontosUsuario: Int,
    val pontosApp: Int,
    val qntVelha: Int
)