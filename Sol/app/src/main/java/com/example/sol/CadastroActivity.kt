package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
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
            mostrarErro("Nome inválido", "O campo 'nome' contém números ou está vazio")
            return
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mostrarErro("Email inválido", "O campo 'email' está vazio ou contém um email inválido")
            return
        }


        if (senha.length < 8 || senha.contains(" ")) {
            mostrarErro("Reforce sua senha", "A senha precisa ter ao menos 8 caracteres e nenhum espaço")
            return
        }
        if (senha.none { it in especiais }) {
            mostrarErro("Reforce sua senha", "Falta um caractere especial (! @ # $ % & * _ -)")
            return
        }
        if (senha.none { it.isUpperCase() }) {
            mostrarErro("Reforce sua senha", "Falta uma letra maiúscula")
            return
        }
        if (senha.none { it.isDigit() }) {
            mostrarErro("Reforce sua senha", "Falta pelo menos um número")
            return
        }


        lifecycleScope.launch(Dispatchers.IO){
            val usuarioExiste = banco.usuarioDAO().buscaPorEmail(email)

            if(usuarioExiste != null){
                withContext(Dispatchers.Main){
                    mostrarErro("Email já cadastrado!", "Já existe uma conta nesse email")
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

    private fun mostrarErro(titulo: String, mensagem: String) {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(titulo)
        msg.setMessage(mensagem)
        msg.setNegativeButton("Fechar") { dialog, _ ->
            dialog.dismiss()
        }
        msg.show()
    }

    private fun msgCadastro() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle("Cadastro realizado com sucesso!!")
        msg.setCancelable(false)
        msg.setPositiveButton("Fechar") { _, _ ->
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