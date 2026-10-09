package com.example.biblioteca

enum class Status(val texto: String) {
    QUERO_LER("Quero ler"),
    LENDO("Lendo"),
    LIDO("Lido")
}

data class Livro(
    val id: Int,
    val titulo: String,
    val autor: String,
    val paginas: Int,
    val sinopse: String,
    val corCapa: Int,
    val status: Status = Status.QUERO_LER,
    val nota: Double? = null
)
