package com.example.biblioteca.dados

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// ---- Modelos que espelham o JSON da Open Library ----

@Serializable
data class BuscaRespostaDto(val docs: List<LivroDto> = emptyList())

@Serializable
data class LivroDto(
    val key: String,
    val title: String? = null,
    @SerialName("author_name") val autores: List<String>? = null,
    @SerialName("first_publish_year") val anoPublicacao: Int? = null,
    @SerialName("cover_i") val capaId: Long? = null
)

// Na API a descrição pode vir como texto simples ou como objeto {"type":..., "value":...}
@Serializable
data class ObraDto(val description: JsonElement? = null)

// ---- Modelos usados pelo app ----

enum class Status(val texto: String) {
    QUERO_LER("Quero ler"),
    LENDO("Lendo"),
    LIDO("Lido")
}

@Serializable
data class Livro(
    val chave: String,
    val titulo: String,
    val autores: String? = null,
    val ano: Int? = null,
    val capaId: Long? = null
) {
    val urlCapa: String?
        get() = capaId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
}

@Serializable
data class LivroSalvo(val livro: Livro, val status: Status)

fun LivroDto.paraLivro() = Livro(
    chave = key,
    titulo = title ?: "Sem título",
    autores = autores?.joinToString(", "),
    ano = anoPublicacao,
    capaId = capaId
)
