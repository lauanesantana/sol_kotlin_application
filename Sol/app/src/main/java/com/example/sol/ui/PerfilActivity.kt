package com.example.sol.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.R
import com.example.sol.data.AppDatabase
import com.example.sol.data.Usuario
import com.example.sol.databinding.ActivityPerfilBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PerfilActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPerfilBinding
    private lateinit var banco: AppDatabase
    private var usuario: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        // mostra o avatar escolhido, se houver
        val avatarEscolhido = AvatarAtual.imagem
        if (avatarEscolhido != null) {
            binding.imgAvatarPerfil.setImageResource(avatarEscolhido)
        }

        binding.btnMinhasCriancas.setOnClickListener {
            val intent = Intent(this, ListaCriancasActivity::class.java)
            startActivity(intent)
        }

        binding.btnEditarDados.setOnClickListener {
            val intent = Intent(this, EditarActivity::class.java)
            startActivity(intent)
        }

        binding.btnSairConta.setOnClickListener { msgSairConta() }

        binding.btnExcluirConta.setOnClickListener { msgExcluirConta() }

        binding.btnVoltarPerfil.setOnClickListener { voltarInicio() }
    }

    // onResume: ao voltar da tela de edição, os dados aparecem atualizados
    override fun onResume() {
        super.onResume()
        carregarDados()
    }

    private fun carregarDados() {
        lifecycleScope.launch(Dispatchers.IO) {
            val logado = banco.logadoDAO().buscar()
            usuario = if (logado != null) {
                banco.usuarioDAO().buscaPorId(logado.idUsuario)
            } else null

            withContext(Dispatchers.Main) {
                val u = usuario
                if (u == null) {
                    // ninguém logado: não tem perfil para mostrar
                    voltarInicio()
                } else {
                    binding.txtNomePerfil.text = u.nome
                    binding.txtEmailPerfil.text = u.email
                }
            }
        }
    }

    private fun msgSairConta() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(R.string.logout_message)
        msg.setNegativeButton(R.string.negative_button) { dialog, _ ->
            dialog.dismiss()
        }
        msg.setPositiveButton(R.string.logout_confirm) { _, _ ->
            lifecycleScope.launch(Dispatchers.IO) {
                banco.logadoDAO().sair()

                withContext(Dispatchers.Main) {
                    AvatarAtual.imagem = null
                    voltarInicio()
                }
            }
        }
        msg.show()
    }

    private fun msgExcluirConta() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(R.string.delete_account_title)
        msg.setMessage(R.string.delete_account_message)
        msg.setNegativeButton(R.string.cancel_button) { dialog, _ ->
            dialog.dismiss()
        }
        msg.setPositiveButton(R.string.delete_button) { _, _ ->
            excluirConta()
        }
        msg.show()
    }

    private fun excluirConta() {
        val u = usuario ?: return

        lifecycleScope.launch(Dispatchers.IO) {
            // apaga os recordes do usuário nos 3 jogos
            banco.memoriaDAO().excluir(u.id)
            banco.sequenciaDAO().excluir(u.id)
            banco.velhaDAO().excluir(u.id)

            // apaga também as crianças cadastradas por esse responsável
            banco.criancaDAO().excluirTodas(u.id)

            // apaga o usuário e desloga
            banco.usuarioDAO().delete(u)
            banco.logadoDAO().sair()

            withContext(Dispatchers.Main) {
                AvatarAtual.imagem = null
                Toast.makeText(this@PerfilActivity, R.string.account_deleted, Toast.LENGTH_SHORT).show()
                voltarInicio()
            }
        }
    }

    private fun voltarInicio() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
