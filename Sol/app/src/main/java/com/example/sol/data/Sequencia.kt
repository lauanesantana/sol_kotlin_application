package com.example.sol.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sequencia")

data class Sequencia(
    @PrimaryKey
    val idUsuario: Int,
    val tempo: Int
)