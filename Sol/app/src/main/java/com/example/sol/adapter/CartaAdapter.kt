package com.example.sol.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sol.model.Carta
import com.example.sol.R
import com.example.sol.databinding.ItemCartaBinding

//o Adapter pega casa Carta e preenche o molde item_carta.xml
class CartaAdapter(
    private val cartas: List<Carta>,
    private val tamanho: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<CartaAdapter.VH>() {

    //aqui cria uma cópia vaia do molde
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = ItemCartaBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        //para ajustar o tamnho das cartas e ficar bonitinho
        binding.imgCarta.layoutParams.width = tamanho
        binding.imgCarta.layoutParams.height = tamanho

        return VH(binding)
    }

    //aqui preenche a cópia com os dados de uma carta
    override fun onBindViewHolder(holder: VH, position: Int){
        val carta = cartas[position]
        val figura: Int

        if(carta.virada || carta.encontrada){
            figura = carta.imagem
        } else {
            figura = R.drawable.versocarta
        }

        holder.binding.imgCarta.setImageResource(figura)

        holder.binding.imgCarta.setOnClickListener {
            onClick(position)
        }
    }

    //aqui conta quantas cartas existem
    override fun getItemCount(): Int {
        return (cartas.size)
    }

    //é tipo uma caixinha que guarda uma cópia do molde
    class VH(val binding: ItemCartaBinding) : RecyclerView.ViewHolder(binding.root)
}