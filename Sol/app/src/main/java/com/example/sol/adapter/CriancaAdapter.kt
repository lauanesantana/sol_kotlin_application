package com.example.sol.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sol.R
import com.example.sol.data.Crianca
import com.example.sol.databinding.ItemCriancaBinding

// mesmo jeito do CartaAdapter: pega cada Crianca e preenche o molde item_crianca.xml
class CriancaAdapter(
    private val criancas: List<Crianca>,
    private val onClick: (Crianca) -> Unit
) : RecyclerView.Adapter<CriancaAdapter.VH>() {

    // cria uma cópia vazia do molde
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCriancaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    // preenche a cópia com os dados de uma criança
    override fun onBindViewHolder(holder: VH, position: Int) {
        val crianca = criancas[position]
        val contexto = holder.itemView.context

        holder.binding.txtNomeCrianca.text = crianca.nome
        holder.binding.txtIdadeCrianca.text =
            contexto.resources.getQuantityString(R.plurals.idade_anos, crianca.idade, crianca.idade)

        // a foto vem do banco como texto, então transformamos em Uri de novo
        holder.binding.imgFotoCrianca.setImageURI(Uri.parse(crianca.fotoUri))

        // ao tocar no item, avisa a tela da lista qual criança foi escolhida
        holder.itemView.setOnClickListener { onClick(crianca) }
    }

    override fun getItemCount(): Int {
        return criancas.size
    }

    class VH(val binding: ItemCriancaBinding) : RecyclerView.ViewHolder(binding.root)
}
