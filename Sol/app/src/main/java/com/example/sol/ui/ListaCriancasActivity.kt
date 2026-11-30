package com.example.sol.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sol.adapter.CriancaAdapter
import com.example.sol.data.AppDatabase
import com.example.sol.data.Crianca
import com.example.sol.databinding.ActivityListaCriancasBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// RF01: lista das crianças do responsável logado (RecyclerView)
class ListaCriancasActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListaCriancasBinding
    private lateinit var banco: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityListaCriancasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        binding.recyclerCriancas.layoutManager = LinearLayoutManager(this)

        // RF03: botão na tela de listagem que abre o cadastro (sem id = criança nova)
        binding.btnAdicionarCrianca.setOnClickListener {
            val intent = Intent(this, CadastroCriancaActivity::class.java)
            startActivity(intent)
        }

        binding.btnVoltarLista.setOnClickListener { finish() }
    }

    // onResume: quando volta do cadastro ou dos detalhes, a lista já aparece atualizada
    override fun onResume() {
        super.onResume()
        carregarLista()
    }

    private fun carregarLista() {
        lifecycleScope.launch(Dispatchers.IO) {
            val logado = banco.logadoDAO().buscar()
            val criancas = if (logado != null) {
                banco.criancaDAO().listar(logado.idUsuario)
            } else emptyList()

            withContext(Dispatchers.Main) {
                binding.recyclerCriancas.adapter = CriancaAdapter(criancas) { crianca ->
                    abrirDetalhes(crianca)
                }

                // se ainda não tem nenhuma criança, mostra o macaquinho com a dica
                if (criancas.isEmpty()) {
                    binding.grupoVazio.visibility = View.VISIBLE
                    binding.recyclerCriancas.visibility = View.GONE
                } else {
                    binding.grupoVazio.visibility = View.GONE
                    binding.recyclerCriancas.visibility = View.VISIBLE
                }
            }
        }
    }

    // RF01: Intent explícita levando o id da criança tocada para a tela de detalhes
    private fun abrirDetalhes(crianca: Crianca) {
        val intent = Intent(this, DetalheCriancaActivity::class.java)
        intent.putExtra("CRIANCA_ID", crianca.id)
        startActivity(intent)
    }
}
