package com.example.biblioteca.telas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioteca.dados.Livro
import com.example.biblioteca.dados.LivroRepository
import com.example.biblioteca.dados.mensagemDeErro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BuscaUiState {
    data object Inicial : BuscaUiState
    data object Carregando : BuscaUiState
    data object Vazio : BuscaUiState
    data class Erro(val mensagem: String) : BuscaUiState
    data class Sucesso(val livros: List<Livro>) : BuscaUiState
}

class BuscaViewModel(private val repositorio: LivroRepository) : ViewModel() {

    private val _termo = MutableStateFlow("")
    val termo: StateFlow<String> = _termo.asStateFlow()

    private val _estado = MutableStateFlow<BuscaUiState>(BuscaUiState.Inicial)
    val estado: StateFlow<BuscaUiState> = _estado.asStateFlow()

    private var jobBusca: Job? = null

    fun alterarTermo(novoTermo: String) {
        _termo.value = novoTermo
    }

    fun buscar() {
        val consulta = _termo.value.trim()
        if (consulta.isEmpty()) return

        jobBusca?.cancel()
        jobBusca = viewModelScope.launch {
            _estado.value = BuscaUiState.Carregando
            _estado.value = try {
                val livros = repositorio.buscar(consulta)
                if (livros.isEmpty()) BuscaUiState.Vazio else BuscaUiState.Sucesso(livros)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BuscaUiState.Erro(mensagemDeErro(e))
            }
        }
    }
}
