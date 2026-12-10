package com.example.biblioteca

import android.app.Application
import com.example.biblioteca.dados.LivroRepository

class BibliotecaApp : Application() {
    val repositorio by lazy { LivroRepository(this) }
}
