package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.data.AppDatabase
import com.example.sol.data.Logado
import com.example.sol.data.Usuario
import com.example.sol.data.UsuarioDAO
import com.example.sol.databinding.ActivityCadastroBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CadastroActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCadastroBinding
    private lateinit var banco: AppDatabase

    private val especiais = listOf('!', '@', '$', '%', '¨', '&', '*', '_', '-', '#')

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        banco = AppDatabase.getInstance(this)

        binding.btnCadastrar.setOnClickListener { cadastrarUsuario() }

        binding.btnSairCadastro.setOnClickListener { voltarInicio() }

        binding.btnConta.setOnClickListener {
            // a tela de login ainda vai ser criada
            Toast.makeText(this, "Tela de login em breve!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cadastrarUsuario() {
        val nome = binding.txtNome.text.toString().trim()
        val email = binding.txtEmail.text.toString().trim()
        val senha = binding.txtSenha.text.toString()

        //regrinhas
        if (nome.isEmpty() || nome.any { it.isDigit() }) {
            mostrarErro(R.string.error_invalid_name_title, R.string.error_invalid_name_message)
            return
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mostrarErro(R.string.error_invalid_email_title, R.string.error_invalid_email_message)
            return
        }


        if (senha.length < 8 || senha.contains(" ")) {
            mostrarErro(R.string.error_weak_password_title, R.string.error_password_length_message)
            return
        }
        if (senha.none { it in especiais }) {
            mostrarErro(R.string.error_weak_password_title, R.string.error_password_special_message)
            return
        }
        if (senha.none { it.isUpperCase() }) {
            mostrarErro(R.string.error_weak_password_title, R.string.error_password_uppercase_message)
            return
        }
        if (senha.none { it.isDigit() }) {
            mostrarErro(R.string.error_weak_password_title, R.string.error_password_digit_message)
            return
        }


        lifecycleScope.launch(Dispatchers.IO){
            val usuarioExiste = banco.usuarioDAO().buscaPorEmail(email)

            if(usuarioExiste != null){
                withContext(Dispatchers.Main){
                    mostrarErro(R.string.error_email_taken_title, R.string.error_email_taken_message)
                }
                return@launch
            }

            val id = banco.usuarioDAO().insert(Usuario(nome = nome, email = email, senha = senha))
            banco.logadoDAO().entrar(Logado(idUsuario = id.toInt()))

            withContext((Dispatchers.Main)){
                msgCadastro()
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

    private fun msgCadastro() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(R.string.signup_success_title)
        msg.setCancelable(false)
        msg.setPositiveButton(R.string.close_button) { _, _ ->
            voltarInicio()
        }
        msg.show()
    }

    private fun voltarInicio() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}