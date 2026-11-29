package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sol.data.AppDatabase
import com.example.sol.data.Memoria
import com.example.sol.data.Sequencia
import com.example.sol.databinding.ActivitySequenciaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SequenciaActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySequenciaBinding
    private lateinit var banco: AppDatabase

    private var idUsuario = -1
    private var fase = 1
    private var atual = 0
    private var recorde: Int = 0
    private val opcoesCorretas = hashMapOf(1 to R.drawable.e, 2 to R.drawable.k, 3 to R.drawable.v, 4 to R.drawable.g, 5 to R.drawable.m)
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySequenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = AppDatabase.getInstance(this)

        binding.btnSair3.setOnClickListener { msgSair() }

        atualizarFase()
        mudarOpcoes()

        iniciarTempo()
        atualizarRecorde()
    }

    
    private fun iniciarTempo() {
        val runnable = object : Runnable {
            override fun run() {
                atual++
                binding.tempo.text = "${atual}s"
                handler.postDelayed(this, 1000)
            }
        }
        handler.postDelayed(runnable, 1000)
    }

    private fun atualizarRecorde(){

        lifecycleScope.launch(Dispatchers.IO){
            val logado = banco.logadoDAO().buscar()

            if(logado != null){
                idUsuario = logado.idUsuario

                val sequencia = banco.sequenciaDAO().buscar(idUsuario)
                if(sequencia != null){
                    recorde = sequencia.tempo
                }
            }

            withContext(Dispatchers.Main){
                binding.recorde.text = "${recorde}s"
            }
        }
    }

    private fun finalizar() {
        handler.removeCallbacksAndMessages(null)
    }

    private fun mudarOpcoes() {
        binding.opcao1.setOnClickListener {
            val letraEscolhida = binding.opcao1.tag as Int
            opcaoEscolhida(letraEscolhida)
        }
        binding.opcao2.setOnClickListener {
            val letraEscolhida = binding.opcao2.tag as Int
            opcaoEscolhida(letraEscolhida)
        }
        binding.opcao3.setOnClickListener {
            val letraEscolhida = binding.opcao3.tag as Int
            opcaoEscolhida(letraEscolhida)
        }
    }

    private fun opcaoEscolhida(letraEscolhida: Int) {
        val letraCorreta = opcoesCorretas[fase]

        if (letraEscolhida == letraCorreta) {
            Toast.makeText(this, R.string.got_it_message, Toast.LENGTH_SHORT).show()
            fase++
            if (fase <= 5) {
                atualizarFase()
            } else {
                finalizar()
                msgFinal()
            }
        } else {
            Toast.makeText(this, R.string.try_again_message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun atualizarFase() {
        when (fase) {
            1 -> {
                binding.letra1.setImageResource(R.drawable.a)
                binding.letra2.setImageResource(R.drawable.b)
                binding.letra3.setImageResource(R.drawable.c)
                binding.letra4.setImageResource(R.drawable.d)
                binding.letra5.setImageResource(R.drawable.interrogacao)
                binding.letra6.setImageDrawable(null)

                binding.opcao1.setImageResource(R.drawable.e)
                binding.opcao1.tag = R.drawable.e
                binding.opcao2.setImageResource(R.drawable.i)
                binding.opcao2.tag = R.drawable.i
                binding.opcao3.setImageResource(R.drawable.f)
                binding.opcao3.tag = R.drawable.f
            }
            2 -> {
                binding.letra1.setImageResource(R.drawable.h)
                binding.letra2.setImageResource(R.drawable.i)
                binding.letra3.setImageResource(R.drawable.j)
                binding.letra4.setImageResource(R.drawable.interrogacao)
                binding.letra5.setImageResource(R.drawable.l)
                binding.letra6.setImageDrawable(null)

                binding.opcao1.setImageResource(R.drawable.m)
                binding.opcao1.tag = R.drawable.m
                binding.opcao2.setImageResource(R.drawable.k)
                binding.opcao2.tag = R.drawable.k
                binding.opcao3.setImageResource(R.drawable.o)
                binding.opcao3.tag = R.drawable.o
            }
            3 -> {
                binding.letra1.setImageResource(R.drawable.u)
                binding.letra2.setImageResource(R.drawable.interrogacao)
                binding.letra3.setImageResource(R.drawable.w)
                binding.letra4.setImageResource(R.drawable.x)
                binding.letra5.setImageResource(R.drawable.y)
                binding.letra6.setImageResource(R.drawable.z)

                binding.opcao1.setImageResource(R.drawable.t)
                binding.opcao1.tag = R.drawable.t
                binding.opcao2.setImageResource(R.drawable.v)
                binding.opcao2.tag = R.drawable.v
                binding.opcao3.setImageResource(R.drawable.s)
                binding.opcao3.tag = R.drawable.s
            }
            4 -> {
                binding.letra1.setImageResource(R.drawable.e)
                binding.letra2.setImageResource(R.drawable.f)
                binding.letra3.setImageResource(R.drawable.interrogacao)
                binding.letra4.setImageResource(R.drawable.h)
                binding.letra5.setImageResource(R.drawable.i)
                binding.letra6.setImageResource(R.drawable.j)

                binding.opcao1.setImageResource(R.drawable.g)
                binding.opcao1.tag = R.drawable.g
                binding.opcao2.setImageResource(R.drawable.l)
                binding.opcao2.tag = R.drawable.l
                binding.opcao3.setImageResource(R.drawable.q)
                binding.opcao3.tag = R.drawable.q
            }
            5 -> {
                binding.letra1.setImageResource(R.drawable.interrogacao)
                binding.letra2.setImageResource(R.drawable.n)
                binding.letra3.setImageResource(R.drawable.o)
                binding.letra4.setImageResource(R.drawable.p)
                binding.letra5.setImageResource(R.drawable.q)
                binding.letra6.setImageResource(R.drawable.r)

                binding.opcao1.setImageResource(R.drawable.w)
                binding.opcao1.tag = R.drawable.w
                binding.opcao2.setImageResource(R.drawable.s)
                binding.opcao2.tag = R.drawable.s
                binding.opcao3.setImageResource(R.drawable.m)
                binding.opcao3.tag = R.drawable.m
            }
        }
    }

    private fun msgFinal() {
        lifecycleScope.launch(Dispatchers.IO) {
            if (idUsuario > 0 && (recorde == 0 || atual < recorde)) {
                banco.sequenciaDAO().salvar(Sequencia(idUsuario = idUsuario, tempo = atual))
            }

            withContext(Dispatchers.Main) {
                val msg = AlertDialog.Builder(this@SequenciaActivity)
                msg.setTitle(R.string.you_won_message)
                msg.setCancelable(false)
                msg.setPositiveButton(R.string.return_button) { _, _ ->
                    val intent = Intent(applicationContext, JogosActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                msg.show()
            }
        }
    }

    private fun msgSair() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle(R.string.quit_message)
        msg.setNegativeButton(R.string.negative_button) { dialog, _ ->
            dialog.dismiss()
        }
        msg.setPositiveButton(R.string.positive_button) { _, _ ->
            val intent = Intent(applicationContext, JogosActivity::class.java)
            startActivity(intent)
            finish()
        }
        msg.show()
    }
}