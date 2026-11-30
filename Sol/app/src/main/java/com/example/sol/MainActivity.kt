package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.data.AppDatabase
import com.example.sol.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var banco: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        binding.btnJogos.setOnClickListener {
            val intent = Intent(this, JogosActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnAvatar.setOnClickListener {
            val intent = Intent(this, AvatarActivity::class.java)
            startActivity(intent)
            finish()
        }
        binding.btnCadastro.setOnClickListener { abrirCadastro() }
        binding.imgCadAvatar.setOnClickListener { abrirCadastro() }

        //vai indicar no canto superior o avatr escolhido
        val avatarEscolhido = AvatarAtual.imagem
        if (avatarEscolhido != null) {
            binding.imgCadAvatar.setImageResource(avatarEscolhido)
        }
    }

    private fun abrirCadastro() {

        lifecycleScope.launch(Dispatchers.IO){
            val logado = banco.logadoDAO().buscar()
            val usuario = if (logado != null) {
                banco.usuarioDAO().buscaPorId(logado.idUsuario)
            } else null

            withContext(Dispatchers.Main){
                if(usuario != null){
                    val intent = Intent(this@MainActivity, PerfilActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    val intent = Intent(this@MainActivity, CadastroActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}