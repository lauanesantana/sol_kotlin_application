package com.example.sol.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// cada criança pertence a um responsável (o usuário que está logado)
@Entity(tableName = "criancas")

data class Crianca(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val idUsuario: Int,
    val nome: String,
    val idade: Int,
    // a imagem é guardada como URI em texto (RF04):
    // pode ser um avatar do app ou uma foto da galeria
    val fotoUri: String
)
