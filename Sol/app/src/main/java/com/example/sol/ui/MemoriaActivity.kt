package com.example.sol.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sol.model.Carta
import com.example.sol.adapter.CartaAdapter
import com.example.sol.model.FaseConfig
import com.example.sol.R
import com.example.sol.data.AppDatabase
import com.example.sol.data.Memoria
import com.example.sol.databinding.ActivityMemoriaBinding
import com.example.sol.model.getConfigFase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MemoriaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMemoriaBinding
    private lateinit var adapter: CartaAdapter
    private lateinit var config: FaseConfig
    private lateinit var banco: AppDatabase

    private var idUsuario = -1
    private var fase = 1
    private var cartas = mutableListOf<Carta>()
    private var handler1 = Handler();
    private var atual: Int = 0
    private var recorde: Int = 0
    private var primeira: Int? = null
    private var segunda: Int? = null
    private var bloqueado = false
    private var paresEncontrados = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMemoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        banco = AppDatabase.getInstance(this)

        fase = intent.getIntExtra("FASE", 1)
        config = getConfigFase(fase)   //aqui buscamos as colunas e as imagens da fase

        cartas = gerarCartas(config.imagens)   //aqui já mostra a lista de cartas embaralhadas


        binding.recyclerCartas.layoutManager = GridLayoutManager(this, config.colunas)

        binding.recyclerCartas.post {
            val densidade = resources.displayMetrics.density
            val margem = (8 * densidade).toInt()
            val maximo = (130 * densidade).toInt()

            val linhas = (cartas.size + config.colunas - 1) / config.colunas

            val largura = binding.recyclerCartas.width / config.colunas
            val altura = binding.recyclerCartas.height / linhas

            val tamanho = minOf(largura, altura) - margem * 2

            adapter = CartaAdapter(cartas, minOf(tamanho, maximo)) { posicao ->
                aoClicarCarta(posicao)
            }
            binding.recyclerCartas.adapter = adapter
        }


        atual = intent.getIntExtra("TEMPO", 0)
        iniciarTempo()
        atualizarRecorde()

        binding.btnSair.setOnClickListener { msgSair() }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler1.removeCallbacksAndMessages(null)
    }


    private fun gerarCartas(imagens: List<Int>): MutableList<Carta> {
        val lista = mutableListOf<Carta>()

        for(i in imagens.indices){
            lista.add(Carta(idPar = i, imagem = imagens[i]))
            lista.add(Carta(idPar = i, imagem = imagens[i]))
        }

        lista.shuffle()
        return lista
    }

    private fun aoClicarCarta(posicao: Int){
        val carta = cartas[posicao]

        if(bloqueado || carta.virada || carta.encontrada){
            return
        }

        carta.virada = true
        adapter.notifyItemChanged(posicao)

        if(primeira == null){
            primeira = posicao
        } else {
            segunda = posicao
            verificarPar()
        }
    }

    private fun verificarPar(){
        val p1 = primeira ?: return
        val p2 = segunda ?: return

        if(cartas[p1].idPar == cartas[p2].idPar) {
            cartas[p1].encontrada = true
            cartas[p2].encontrada = true

            primeira = null
            segunda = null
            paresEncontrados++

            if(paresEncontrados == adapter.itemCount / 2){
                terminouFase()
            }

        } else {
            bloqueado = true

            handler1.postDelayed(object:Runnable {
                override fun run() {
                    cartas[p1].virada = false
                    cartas[p2].virada = false

                    adapter.notifyItemChanged(p1)
                    adapter.notifyItemChanged(p2)

                    primeira = null
                    segunda = null
                    bloqueado = false
                }
            }, 1000);
        }
    }

    private fun iniciarTempo(){
        handler1.postDelayed(object:Runnable {
            override fun run() {
                atual++;
                binding.tempo1.setText(atual.toString() + "s");
                handler1.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private fun atualizarRecorde(){

        lifecycleScope.launch(Dispatchers.IO){
            val logado = banco.logadoDAO().buscar()

            if(logado != null){
                idUsuario = logado.idUsuario

                val memoria = banco.memoriaDAO().buscar(idUsuario)
                if(memoria != null){
                    recorde = memoria.tempo
                }
            }

            withContext(Dispatchers.Main){
                binding.recorde1.text = "${recorde}s"
            }
        }
    }

    private fun terminouFase(){
        handler1.removeCallbacksAndMessages(null)

        if(fase < 5){
            val intent = Intent(this, MemoriaActivity::class.java)

            intent.putExtra("FASE", fase + 1)
            intent.putExtra("TEMPO", atual)

            startActivity(intent)
            finish()

        } else {
            msgFinal()
        }
    }

    private fun msgFinal() {
        lifecycleScope.launch(Dispatchers.IO) {
            if (idUsuario > 0 && (recorde == 0 || atual < recorde)) {
                banco.memoriaDAO().salvar(Memoria(idUsuario = idUsuario, tempo = atual))
            }

            withContext(Dispatchers.Main) {
                val msg = AlertDialog.Builder(this@MemoriaActivity)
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