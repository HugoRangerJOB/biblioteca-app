package com.example.biblioteca

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.biblioteca.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listaLivros.layoutManager = LinearLayoutManager(this)
        binding.listaLivros.adapter = LivroAdapter(DadosMock.livros) { livro ->
            val intent = Intent(this, DetalheActivity::class.java)
            intent.putExtra("livro_id", livro.id)
            startActivity(intent)
        }
    }
}
