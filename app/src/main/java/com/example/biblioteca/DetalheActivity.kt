package com.example.biblioteca

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.biblioteca.databinding.ActivityDetalheBinding

class DetalheActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalheBinding
    private lateinit var livro: Livro

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalheBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getIntExtra("livro_id", -1)
        val encontrado = DadosMock.buscarPorId(id)
        if (encontrado == null) {
            finish()
            return
        }
        livro = encontrado

        binding.imgCapa.setBackgroundColor(livro.corCapa)
        binding.txtTitulo.text = livro.titulo
        binding.txtAutor.text = livro.autor
        binding.txtPaginas.text = "${livro.paginas} páginas"
        binding.txtSinopse.text = livro.sinopse
        binding.txtNota.text = livro.nota?.let { "Minha nota: $it" } ?: "Ainda sem nota"

        atualizarStatus()

        binding.btnStatus.setOnClickListener {
            val proximo = Status.values()[(livro.status.ordinal + 1) % Status.values().size]
            livro = livro.copy(status = proximo)
            atualizarStatus()
        }

        binding.btnVoltar.setOnClickListener { finish() }
    }

    private fun atualizarStatus() {
        binding.txtStatus.text = "Status: ${livro.status.texto}"
        val proximo = Status.values()[(livro.status.ordinal + 1) % Status.values().size]
        binding.btnStatus.text = "Mudar para: ${proximo.texto}"
    }
}
