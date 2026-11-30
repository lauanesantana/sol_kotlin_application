package com.example.sol.ui

import android.os.Bundle
import android.util.Patterns
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.R
import com.example.sol.data.AppDatabase
import com.example.sol.data.Usuario
import com.example.sol.databinding.ActivityEditarBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditarBinding
    private lateinit var banco: AppDatabase
    private var usuario: Usuario? = null

    // mesmas regras de senha do cadastro
    private val especiais = listOf('!', '@', '$', '%', '¨', '&', '*', '_', '-', '#')

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        carregarDados()

        binding.btnSalvarEdicao.setOnClickListener { salvar() }

        // volta para o perfil (que recarrega no onResume)
        binding.btnVoltarEdicao.setOnClickListener { finish() }
    }

    // preenche os campos com os dados atuais
    private fun carregarDados() {
        lifecycleScope.launch(Dispatchers.IO) {
            val logado = banco.logadoDAO().buscar()
            usuario = if (logado != null) {
                banco.usuarioDAO().buscaPorId(logado.idUsuario)
            } else null

            withContext(Dispatchers.Main) {
                val u = usuario
                if (u == null) {
                    finish()
                } else {
                    binding.txtNomeEdicao.setText(u.nome)
                    binding.txtEmailEdicao.setText(u.email)
                }
            }
        }
    }

    private fun salvar() {
        val u = usuario ?: return

        val nome = binding.txtNomeEdicao.text.toString().trim()
        val email = binding.txtEmailEdicao.text.toString().trim()
        val novaSenha = binding.txtNovaSenha.text.toString()
        val confirmaSenha = binding.txtConfirmaSenha.text.toString()

        if (nome.isEmpty() || nome.any { it.isDigit() }) {
            mostrarErro(R.string.error_invalid_name_title, R.string.error_invalid_name_message)
            return
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mostrarErro(R.string.error_invalid_email_title, R.string.error_invalid_email_message)
            return
        }

        // a senha só muda se algo for digitado; vazio = mantém a senha atual
        var senhaFinal = u.senha
        if (novaSenha.isNotEmpty()) {
            if (novaSenha != confirmaSenha) {
                mostrarErro(R.string.error_password_mismatch_title, R.string.error_password_mismatch_message)
                return
            }
            if (novaSenha.length < 8 || novaSenha.contains(" ")) {
                mostrarErro(R.string.error_weak_password_title, R.string.error_password_length_message)
                return
            }
            if (novaSenha.none { it in especiais }) {
                mostrarErro(R.string.error_weak_password_title, R.string.error_password_special_message)
                return
            }
            if (novaSenha.none { it.isUpperCase() }) {
                mostrarErro(R.string.error_weak_password_title, R.string.error_password_uppercase_message)
                return
            }
            if (novaSenha.none { it.isDigit() }) {
                mostrarErro(R.string.error_weak_password_title, R.string.error_password_digit_message)
                return
            }
            senhaFinal = novaSenha
        }

        lifecycleScope.launch(Dispatchers.IO) {
            // não deixa usar um email que já é de outra conta
            val dono = banco.usuarioDAO().buscaPorEmail(email)
            if (dono != null && dono.id != u.id) {
                withContext(Dispatchers.Main) {
                    mostrarErro(R.string.error_email_taken_title, R.string.error_email_taken_message)
                }
                return@launch
            }

            // copy() mantém o mesmo id e troca só o que foi editado
            banco.usuarioDAO().update(u.copy(nome = nome, email = email, senha = senhaFinal))

            withContext(Dispatchers.Main) {
                msgSalvo()
            }
        }
    }

    private fun mostrarErro(@StringRes titulo: Int, @StringRes mensagem: Int) {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(titulo)
        msg.setMessage(mensagem)
        msg.setNegativeButton(R.string.close_button) { dialog, _ ->
            dialog.dismiss()
        }
        msg.show()
    }

    private fun msgSalvo() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(R.string.update_success_title)
        msg.setCancelable(false)
        msg.setPositiveButton(R.string.close_button) { _, _ ->
            finish()
        }
        msg.show()
    }
}
