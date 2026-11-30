package com.example.sol.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.R
import com.example.sol.data.AppDatabase
import com.example.sol.data.Crianca
import com.example.sol.databinding.ActivityCadastroCriancaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// RF03: a mesma tela serve para cadastrar uma criança nova e para editar uma que já existe
class CadastroCriancaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCadastroCriancaBinding
    private lateinit var banco: AppDatabase

    // nomes das imagens dos avatares (as mesmas da tela de Avatares)
    private val avatares = listOf(
        "musica", "reporter", "piratas", "carnaval", "cheerleader", "engineer",
        "scientist", "gardening", "snow", "bowling", "detective", "fan",
        "police", "witch", "witch2", "jungle", "zombie"
    )
    private var posicao = 0

    // a imagem escolhida, sempre como texto de URI (é isso que vai para o banco)
    private var fotoUri = ""

    // se veio um id, estamos editando; se for 0, é cadastro novo
    private var idCrianca = 0
    private var criancaAtual: Crianca? = null

    // abre a galeria do celular para escolher uma foto
    private val escolherFoto =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                // pede permissão permanente para ler a foto,
                // senão ela some quando o app for fechado e aberto de novo
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                fotoUri = uri.toString()
                binding.imgPreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCadastroCriancaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        idCrianca = intent.getIntExtra("CRIANCA_ID", 0)

        if (idCrianca == 0) {
            // cadastro novo: começa no primeiro avatar
            mostrarAvatar()
        } else {
            // edição: troca os textos e preenche os campos
            binding.tituloCadastroCrianca.setText(R.string.title_edit_child)
            carregarCrianca()
        }

        binding.btnAvatarAnterior.setOnClickListener {
            posicao = if (posicao == 0) avatares.size - 1 else posicao - 1
            mostrarAvatar()
        }

        binding.btnAvatarProximo.setOnClickListener {
            posicao = if (posicao == avatares.size - 1) 0 else posicao + 1
            mostrarAvatar()
        }

        binding.btnGaleria.setOnClickListener {
            escolherFoto.launch(arrayOf("image/*"))
        }

        binding.btnSalvarCrianca.setOnClickListener { salvar() }

        binding.btnFecharCadastroCrianca.setOnClickListener { finish() }
    }

    // monta a URI do avatar pelo nome da imagem, ex: android.resource://com.example.sol/drawable/piratas
    private fun uriDoAvatar(nome: String): String {
        return "android.resource://$packageName/drawable/$nome"
    }

    private fun mostrarAvatar() {
        fotoUri = uriDoAvatar(avatares[posicao])
        binding.imgPreview.setImageURI(Uri.parse(fotoUri))
    }

    private fun carregarCrianca() {
        lifecycleScope.launch(Dispatchers.IO) {
            criancaAtual = banco.criancaDAO().buscaPorId(idCrianca)

            withContext(Dispatchers.Main) {
                val c = criancaAtual
                if (c == null) {
                    finish()
                } else {
                    binding.txtNomeCrianca.setText(c.nome)
                    binding.txtIdadeCrianca.setText(c.idade.toString())
                    fotoUri = c.fotoUri
                    binding.imgPreview.setImageURI(Uri.parse(fotoUri))

                    // se a imagem salva for um avatar, as setinhas continuam de onde ela está
                    val indice = avatares.indexOfFirst { uriDoAvatar(it) == c.fotoUri }
                    if (indice >= 0) posicao = indice
                }
            }
        }
    }

    private fun salvar() {
        val nome = binding.txtNomeCrianca.text.toString().trim()
        val idade = binding.txtIdadeCrianca.text.toString().toIntOrNull()

        // mesmas regras de nome do cadastro do responsável
        if (nome.isEmpty() || nome.any { it.isDigit() }) {
            mostrarErro(R.string.error_invalid_name_title, R.string.error_invalid_name_message)
            return
        }

        // o Sol é para crianças pequenas, então a idade vai de 1 a 12
        if (idade == null || idade < 1 || idade > 12) {
            mostrarErro(R.string.error_invalid_age_title, R.string.error_invalid_age_message)
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val logado = banco.logadoDAO().buscar()
            if (logado == null) {
                withContext(Dispatchers.Main) { finish() }
                return@launch
            }

            val c = criancaAtual
            if (c == null) {
                banco.criancaDAO().insert(
                    Crianca(idUsuario = logado.idUsuario, nome = nome, idade = idade, fotoUri = fotoUri)
                )
            } else {
                // copy() mantém o mesmo id e troca só o que foi editado
                banco.criancaDAO().update(c.copy(nome = nome, idade = idade, fotoUri = fotoUri))
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(this@CadastroCriancaActivity, R.string.child_saved, Toast.LENGTH_SHORT).show()
                // volta para a tela anterior (lista ou detalhes), que recarrega no onResume
                finish()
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
}
