package com.example.sol.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sol.R
import com.example.sol.databinding.ActivityAvatarBinding

//Atenção: ainda estamos sem banco de dados associado
object AvatarAtual {
    var imagem: Int? = null
}

class AvatarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAvatarBinding

    private val avatares = listOf(
        Pair(R.drawable.musica, R.string.avatar_musician),
        Pair(R.drawable.reporter, R.string.avatar_reporter),
        Pair(R.drawable.piratas, R.string.avatar_pirate),
        Pair(R.drawable.carnaval, R.string.avatar_carnival),
        Pair(R.drawable.cheerleader, R.string.avatar_cheerleader),
        Pair(R.drawable.engineer, R.string.avatar_engineer),
        Pair(R.drawable.scientist, R.string.avatar_scientist),
        Pair(R.drawable.gardening, R.string.avatar_gardener),
        Pair(R.drawable.snow, R.string.avatar_snowman),
        Pair(R.drawable.bowling, R.string.avatar_bowling),
        Pair(R.drawable.detective, R.string.avatar_detective),
        Pair(R.drawable.fan, R.string.avatar_fan),
        Pair(R.drawable.police, R.string.avatar_police),
        Pair(R.drawable.witch, R.string.avatar_witch),
        Pair(R.drawable.witch2, R.string.avatar_wizard),
        Pair(R.drawable.jungle, R.string.avatar_explorer),
        Pair(R.drawable.zombie, R.string.avatar_zombie)
    )

    private var posicao = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAvatarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Se já existe um avatar escolhido, a tela abre nele
        val escolhido = AvatarAtual.imagem
        if (escolhido != null) {
            val indice = avatares.indexOfFirst { it.first == escolhido }
            if (indice >= 0) posicao = indice
            binding.avatarCabecalho.setImageResource(escolhido)
        }

        mostrarAvatar()

        binding.btnAnterior.setOnClickListener {
            // volta um; se estiver no primeiro, vai para o último
            posicao = if (posicao == 0) avatares.size - 1 else posicao - 1
            mostrarAvatar()
        }

        binding.btnProximo.setOnClickListener {
            // avança um; se estiver no último, volta para o primeiro
            posicao = if (posicao == avatares.size - 1) 0 else posicao + 1
            mostrarAvatar()
        }

        binding.btnSelecionar.setOnClickListener {
            AvatarAtual.imagem = avatares[posicao].first
            Toast.makeText(this, R.string.avatar_chosen, Toast.LENGTH_SHORT).show()
            voltarInicio()
        }

        binding.voltarAvatar.setOnClickListener {
            voltarInicio()
        }
    }

    private fun mostrarAvatar() {
        val (imagem, nome) = avatares[posicao]
        binding.avatarGrande.setImageResource(imagem)
        binding.nomeAvatar.setText(nome)
        binding.contador.text = getString(R.string.avatar_counter, posicao + 1, avatares.size)
    }

    private fun voltarInicio() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}