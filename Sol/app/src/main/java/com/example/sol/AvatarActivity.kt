package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sol.databinding.ActivityAvatarBinding

//Atenção: ainda estamos sem banco de dados associado
object AvatarAtual {
    var imagem: Int? = null
}

class AvatarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAvatarBinding

    private val avatares = listOf(
        Pair(R.drawable.musica, "Músico"),
        Pair(R.drawable.reporter, "Repórter"),
        Pair(R.drawable.piratas, "Pirata"),
        Pair(R.drawable.carnaval, "Carnaval"),
        Pair(R.drawable.cheerleader, "Líder de torcida"),
        Pair(R.drawable.engineer, "Engenheiro"),
        Pair(R.drawable.scientist, "Cientista"),
        Pair(R.drawable.gardening, "Jardineiro"),
        Pair(R.drawable.snow, "Boneco de neve"),
        Pair(R.drawable.bowling, "Boliche"),
        Pair(R.drawable.detective, "Detetive"),
        Pair(R.drawable.fan, "Leque"),
        Pair(R.drawable.police, "Policial"),
        Pair(R.drawable.witch, "Bruxinha"),
        Pair(R.drawable.witch2, "Mago"),
        Pair(R.drawable.jungle, "Explorador"),
        Pair(R.drawable.zombie, "Zumbi")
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
            Toast.makeText(this, "Avatar escolhido!", Toast.LENGTH_SHORT).show()
            voltarInicio()
        }

        binding.voltarAvatar.setOnClickListener {
            voltarInicio()
        }
    }

    private fun mostrarAvatar() {
        val (imagem, nome) = avatares[posicao]
        binding.avatarGrande.setImageResource(imagem)
        binding.nomeAvatar.text = nome
        binding.contador.text = "${posicao + 1} / ${avatares.size}"
    }

    private fun voltarInicio() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}