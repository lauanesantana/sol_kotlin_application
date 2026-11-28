package com.example.sol

import androidx.core.app.ActivityCompat

//aqui guardamos informações e o status de uma carta
data class Carta(
    val idPar: Int,                   //duas cartas de um par têm o mesmo id
    val imagem: Int,                  //a figura da carta
    var virada: Boolean = false,      //fica 'true' se o jogador clicar na carta e exibir a figura
    var encontrada: Boolean = false   //fica 'true' se o par for encontrado
)