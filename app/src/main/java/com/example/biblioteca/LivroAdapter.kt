package com.example.biblioteca

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.biblioteca.databinding.ItemLivroBinding

class LivroAdapter(
    private val livros: List<Livro>,
    private val aoClicar: (Livro) -> Unit
) : RecyclerView.Adapter<LivroAdapter.LivroViewHolder>() {

    class LivroViewHolder(val binding: ItemLivroBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val binding = ItemLivroBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LivroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = livros[position]
        with(holder.binding) {
            imgCapa.setBackgroundColor(livro.corCapa)
            txtTitulo.text = livro.titulo
            txtAutor.text = livro.autor
            txtStatus.text = livro.status.texto
            root.setOnClickListener { aoClicar(livro) }
        }
    }

    override fun getItemCount() = livros.size
}
