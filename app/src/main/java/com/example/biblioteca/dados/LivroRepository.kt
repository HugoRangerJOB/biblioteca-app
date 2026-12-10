package com.example.biblioteca.dados

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class ErroHttp(val codigo: Int) : IOException("HTTP $codigo")

fun mensagemDeErro(erro: Throwable): String = when (erro) {
    is ErroHttp -> "O servidor respondeu com erro (código ${erro.codigo}). Tente novamente em instantes."
    is SerializationException -> "Não foi possível entender a resposta do servidor."
    is IOException -> "Sem conexão com a internet. Verifique sua rede e tente novamente."
    else -> "Ocorreu um erro inesperado."
}

class LivroRepository(contexto: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val arquivoEstante = File(contexto.applicationContext.filesDir, "estante.json")

    // null = ainda não carregada do arquivo
    private val _estante = MutableStateFlow<List<LivroSalvo>?>(null)
    val estante: StateFlow<List<LivroSalvo>?> = _estante.asStateFlow()
    private val trava = Mutex()

    // ---------- API remota ----------

    suspend fun buscar(termo: String): List<Livro> = withContext(Dispatchers.IO) {
        val consulta = URLEncoder.encode(termo, "UTF-8")
        val url = "https://openlibrary.org/search.json?q=$consulta" +
            "&fields=key,title,author_name,first_publish_year,cover_i&limit=30"
        val resposta = json.decodeFromString<BuscaRespostaDto>(baixar(url))
        resposta.docs.map { it.paraLivro() }.distinctBy { it.chave }
    }

    suspend fun buscarDescricao(chave: String): String? = withContext(Dispatchers.IO) {
        val obra = json.decodeFromString<ObraDto>(baixar("https://openlibrary.org$chave.json"))
        obra.description.comoTexto()
    }

    private fun JsonElement?.comoTexto(): String? {
        val texto = when (this) {
            is JsonPrimitive -> contentOrNull
            is JsonObject -> (this["value"] as? JsonPrimitive)?.contentOrNull
            else -> null
        }
        return texto?.takeIf { it.isNotBlank() }
    }

    private fun baixar(endereco: String): String {
        val conexao = URL(endereco).openConnection() as HttpURLConnection
        try {
            conexao.connectTimeout = 10_000
            conexao.readTimeout = 15_000
            conexao.setRequestProperty("User-Agent", "MinhaBiblioteca/1.0 (trabalho academico)")
            conexao.setRequestProperty("Accept", "application/json")
            val codigo = conexao.responseCode
            if (codigo !in 200..299) throw ErroHttp(codigo)
            return conexao.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conexao.disconnect()
        }
    }

    // ---------- Estante local (arquivo JSON) ----------

    suspend fun carregarEstante() {
        trava.withLock {
            if (_estante.value == null) {
                _estante.value = withContext(Dispatchers.IO) { lerArquivo() }
            }
        }
    }

    suspend fun salvar(livro: Livro, status: Status) {
        trava.withLock {
            val atual = _estante.value ?: withContext(Dispatchers.IO) { lerArquivo() }
            val nova = atual.filterNot { it.livro.chave == livro.chave } + LivroSalvo(livro, status)
            gravar(nova)
            _estante.value = nova
        }
    }

    suspend fun remover(chave: String) {
        trava.withLock {
            val atual = _estante.value ?: withContext(Dispatchers.IO) { lerArquivo() }
            val nova = atual.filterNot { it.livro.chave == chave }
            gravar(nova)
            _estante.value = nova
        }
    }

    private suspend fun gravar(lista: List<LivroSalvo>) = withContext(Dispatchers.IO) {
        arquivoEstante.writeText(json.encodeToString(lista))
    }

    private fun lerArquivo(): List<LivroSalvo> {
        if (!arquivoEstante.exists()) return emptyList()
        return try {
            json.decodeFromString(arquivoEstante.readText())
        } catch (e: SerializationException) {
            emptyList()
        }
    }
}
