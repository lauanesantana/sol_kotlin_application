package com.example.sol.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memoria")

data class Memoria(
    @PrimaryKey
    val idUsuario: Int,
    val tempo: Int
)