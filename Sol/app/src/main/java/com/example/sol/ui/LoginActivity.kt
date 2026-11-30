package com.example.sol.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.R
import com.example.sol.data.AppDatabase
import com.example.sol.data.Logado
import com.example.sol.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var banco: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        binding.btnEntrar.setOnClickListener { entrar() }

        binding.btnSairLogin.setOnClickListener { voltarInicio() }

        // quem ainda não tem conta vai para o cadastro
        binding.btnIrCadastro.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun entrar() {
        val email = binding.txtEmailLogin.text.toString().trim()
        val senha = binding.txtSenhaLogin.text.toString()

        if (email.isEmpty() || senha.isEmpty()) {
            mostrarErro(R.string.error_empty_fields_title, R.string.error_empty_fields_message)
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            // usa a função login() que já existe no UsuarioDAO
            val usuario = banco.usuarioDAO().login(email, senha)

            if (usuario == null) {
                withContext(Dispatchers.Main) {
                    mostrarErro(R.string.error_login_title, R.string.error_login_message)
                }
                return@launch
            }

            // marca quem está logado (mesma tabela usada no cadastro e nos jogos)
            banco.logadoDAO().entrar(Logado(idUsuario = usuario.id))

            withContext(Dispatchers.Main) {
                voltarInicio()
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

    private fun voltarInicio() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
