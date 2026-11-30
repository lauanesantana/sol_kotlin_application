package com.example.sol.model

import com.example.sol.R

//aqui criamos um ficha para guardar informações sobre uma fase
data class FaseConfig(
    val colunas: Int,       //quantas colunas a fase tem (para posicionar as cartas)
    val imagens: List<Int>  //quais são as figuras usadas na fase
)

//aqui recebemos o número da fase e devolve a ficha dela preenchida
fun getConfigFase(fase: Int): FaseConfig = when (fase) {
    1 -> FaseConfig(
        colunas = 2,
        imagens = listOf(R.drawable.cereja, R.drawable.kiwi, R.drawable.manga)
    )
    2 -> FaseConfig(
        colunas = 2,
        imagens = listOf(R.drawable.abacaxi, R.drawable.cenoura, R.drawable.lima, R.drawable.brocolis)
    )
    3 -> FaseConfig(
        colunas = 3,
        imagens = listOf(R.drawable.couveflor, R.drawable.kiwi, R.drawable.morango, R.drawable.tomates, R.drawable.tangerina, R.drawable.milho)
    )
    4 -> FaseConfig(
        colunas = 4,
        imagens = listOf(R.drawable.ervilha, R.drawable.melancia, R.drawable.maca, R.drawable.banana, R.drawable.cereja, R.drawable.lima, R.drawable.cenoura, R.drawable.abacaxi)
    )
    5 -> FaseConfig(
        colunas = 4,
        imagens = listOf(R.drawable.banana, R.drawable.maca, R.drawable.ervilha, R.drawable.brocolis, R.drawable.couveflor, R.drawable.milho, R.drawable.melancia, R.drawable.cenoura, R.drawable.manga, R.drawable.abacaxi)
    )
    else -> getConfigFase(1)
}