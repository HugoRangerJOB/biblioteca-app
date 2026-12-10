package com.example.biblioteca.navegacao

import androidx.navigation3.runtime.NavKey
import com.example.biblioteca.dados.Livro
import kotlinx.serialization.Serializable

@Serializable
data object Busca : NavKey

@Serializable
data object Estante : NavKey

// O livro escolhido viaja como argumento da rota
@Serializable
data class Detalhe(val livro: Livro) : NavKey
