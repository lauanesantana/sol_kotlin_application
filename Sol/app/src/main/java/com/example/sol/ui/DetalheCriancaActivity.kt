package com.example.sol.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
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
import com.example.sol.data.Crianca
import com.example.sol.databinding.ActivityDetalheCriancaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// RF01: tela de detalhes da criança que foi tocada na lista
class








DetalheCriancaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalheCriancaBinding
    private lateinit var banco: AppDatabase

    private var idCrianca = 0
    private var crianca: Crianca? = null
    private var emailResponsavel = ""

    // textos dos recordes já prontos, para mostrar na tela e mandar no relatório
    private var textoMemoria = ""
    private var textoSequencia = ""
    private var textoVelha = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetalheCriancaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        // o id veio da lista pela Intent explícita
        idCrianca = intent.getIntExtra("CRIANCA_ID", 0)

        // RF03: editar abre a mesma tela de cadastro, mas levando o id
        binding.btnEditarCrianca.setOnClickListener {
            val intent = Intent(this, CadastroCriancaActivity::class.java)
            intent.putExtra("CRIANCA_ID", idCrianca)
            startActivity(intent)
        }

        binding.btnEnviarRelatorio.setOnClickListener { enviarRelatorio() }

        binding.btnExcluirCrianca.setOnClickListener { msgExcluir() }

        binding.btnVoltarDetalhe.setOnClickListener { finish() }
    }

    // onResume: depois de editar, a tela já mostra os dados novos
    override fun onResume() {
        super.onResume()
        carregarDados()
    }

    private fun carregarDados() {
        lifecycleScope.launch(Dispatchers.IO) {
            crianca = banco.criancaDAO().buscaPorId(idCrianca)

            // recordes da família (tabelas que já existiam, só lendo)
            val logado = banco.logadoDAO().buscar()
            var memoria = 0
            var sequencia = 0
            var vitorias = 0
            if (logado != null) {
                emailResponsavel = banco.usuarioDAO().buscaPorId(logado.idUsuario)?.email ?: ""
                memoria = banco.memoriaDAO().buscar(logado.idUsuario)?.tempo ?: 0
                sequencia = banco.sequenciaDAO().buscar(logado.idUsuario)?.tempo ?: 0
                vitorias = banco.velhaDAO().buscar(logado.idUsuario)?.pontosUsuario ?: 0
            }

            withContext(Dispatchers.Main) {
                val c = crianca
                if (c == null) {
                    // a criança não existe mais (ex: foi excluída)
                    finish()
                    return@withContext
                }

                binding.imgFotoDetalhe.setImageURI(Uri.parse(c.fotoUri))
                binding.txtNomeDetalhe.text = c.nome
                binding.txtIdadeDetalhe.text = resources.getQuantityString(R.plurals.idade_anos, c.idade, c.idade)

                // tempo 0 quer dizer que ainda não jogou
                textoMemoria = if (memoria > 0) getString(R.string.record_seconds, memoria) else getString(
                    R.string.record_none)
                textoSequencia = if (sequencia > 0) getString(R.string.record_seconds, sequencia) else getString(
                    R.string.record_none)
                textoVelha = getString(R.string.record_wins, vitorias)

                binding.valorMemoria.text = textoMemoria
                binding.valorSequencia.text = textoSequencia
                binding.valorVelha.text = textoVelha
            }
        }
    }

    // RF02: Intent implícita que abre o app de email já preenchido
    private fun enviarRelatorio() {
        val c = crianca ?: return

        val idade = resources.getQuantityString(R.plurals.idade_anos, c.idade, c.idade)
        val assunto = getString(R.string.report_subject, c.nome)
        val texto = getString(R.string.report_body, c.nome, idade, textoMemoria, textoSequencia, textoVelha)

        // Action: ACTION_SENDTO (o que fazer) / Data: mailto: (para quem)
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:$emailResponsavel")
        intent.putExtra(Intent.EXTRA_SUBJECT, assunto)
        intent.putExtra(Intent.EXTRA_TEXT, texto)

        // se o celular não tiver app de email, avisa em vez de fechar o app
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_no_email_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun msgExcluir() {
        val c = crianca ?: return

        val msg = AlertDialog.Builder(this)
        msg.setTitle(getString(R.string.delete_child_title, c.nome))
        msg.setMessage(R.string.delete_child_message)
        msg.setNegativeButton(R.string.cancel_button) { dialog, _ ->
            dialog.dismiss()
        }
        msg.setPositiveButton(R.string.delete_button) { _, _ ->
            lifecycleScope.launch(Dispatchers.IO) {
                banco.criancaDAO().delete(c)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DetalheCriancaActivity, R.string.child_deleted, Toast.LENGTH_SHORT).show()
                    // volta para a lista, que recarrega sozinha no onResume
                    finish()
                }
            }
        }
        msg.show()
    }
}
