package com.example.sol

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sol.databinding.ActivityMemoriaBinding

class MemoriaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMemoriaBinding
    private lateinit var adapter: CartaAdapter
    private lateinit var config: FaseConfig
    private var fase = 1
    private var cartas = mutableListOf<Carta>()
    private var handler1 = Handler();
    private var atual: Int = 0
    private var primeira: Int? = null
    private var segunda: Int? = null
    private var bloqueado = false
    private var paresEncontrados = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMemoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

            adapter = CartaAdapter(cartas, minOf(tamanho, maximo)) {
                    posicao -> aoClicarCarta(posicao)
            }
            binding.recyclerCartas.adapter = adapter
        }


        atual = intent.getIntExtra("TEMPO", 0)
        iniciarTempo()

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

    private fun terminouFase(){
        handler1.removeCallbacksAndMessages(null)

        if(fase < 5){
            val intent = Intent(this, MemoriaActivity::class.java)

            intent.putExtra("FASE", fase + 1)
            intent.putExtra("TEMPO", atual)

            startActivity(intent)
            finish()

        } else {
            val msg = AlertDialog.Builder(this)
            msg.setTitle("Você venceu, pequeno gênio!")
            msg.setPositiveButton("Voltar ao menu") { _, _ ->
                val intent = Intent(applicationContext, JogosActivity::class.java)
                startActivity(intent)
                finish()
            }
            msg.show()
        }
    }

    private fun msgSair() {
        val msg = AlertDialog.Builder(this)
        msg.setTitle("Deseja mesmo sair do jogo?")
        msg.setNegativeButton("Não") { dialog, _ ->
            dialog.dismiss()
        }
        msg.setPositiveButton("Sim") { _, _ ->
            val intent = Intent(applicationContext, JogosActivity::class.java)
            startActivity(intent)
            finish()
        }
        msg.show()
    }
}