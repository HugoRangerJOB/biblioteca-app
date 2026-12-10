package com.example.biblioteca.telas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioteca.dados.Livro
import com.example.biblioteca.dados.LivroRepository
import com.example.biblioteca.dados.Status
import com.example.biblioteca.dados.mensagemDeErro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface DescricaoState {
    data object Carregando : DescricaoState
    data class Erro(val mensagem: String) : DescricaoState
    // texto é opcional: nem todo livro tem descrição
    data class Sucesso(val texto: String?) : DescricaoState
}

data class DetalheUiState(
    val descricao: DescricaoState = DescricaoState.Carregando,
    val status: Status? = null,
    val erroAoSalvar: Boolean = false
)

class DetalheViewModel(
    val livro: Livro,
    private val repositorio: LivroRepository
) : ViewModel() {

    private val _descricao = MutableStateFlow<DescricaoState>(DescricaoState.Carregando)
    private val _erroAoSalvar = MutableStateFlow(false)

    val estado: StateFlow<DetalheUiState> = combine(
        _descricao,
        repositorio.estante,
        _erroAoSalvar
    ) { descricao, estante, erro ->
        val statusAtual = estante?.firstOrNull { it.livro.chave == livro.chave }?.status
        DetalheUiState(descricao, statusAtual, erro)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalheUiState())

    init {
        viewModelScope.launch { repositorio.carregarEstante() }
        carregarDescricao()
    }

    fun carregarDescricao() {
        viewModelScope.launch {
            _descricao.value = DescricaoState.Carregando
            _descricao.value = try {
                DescricaoState.Sucesso(repositorio.buscarDescricao(livro.chave))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DescricaoState.Erro(mensagemDeErro(e))
            }
        }
    }

    fun definirStatus(status: Status) = gravar { repositorio.salvar(livro, status) }

    fun removerDaEstante() = gravar { repositorio.remover(livro.chave) }

    private fun gravar(operacao: suspend () -> Unit) {
        viewModelScope.launch {
            _erroAoSalvar.value = try {
                operacao()
                false
            } catch (e: IOException) {
                true
            }
        }
    }
}
