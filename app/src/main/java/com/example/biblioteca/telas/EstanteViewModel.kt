package com.example.biblioteca.telas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioteca.dados.LivroRepository
import com.example.biblioteca.dados.LivroSalvo
import com.example.biblioteca.dados.Status
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EstanteUiState {
    data object Carregando : EstanteUiState
    data object Vazia : EstanteUiState
    data class Conteudo(val itens: List<LivroSalvo>) : EstanteUiState
}

class EstanteViewModel(repositorio: LivroRepository) : ViewModel() {

    private val _filtro = MutableStateFlow<Status?>(null)
    val filtro: StateFlow<Status?> = _filtro.asStateFlow()

    val estado: StateFlow<EstanteUiState> = combine(repositorio.estante, _filtro) { lista, filtroAtual ->
        when {
            lista == null -> EstanteUiState.Carregando
            lista.isEmpty() -> EstanteUiState.Vazia
            else -> EstanteUiState.Conteudo(
                lista.filter { filtroAtual == null || it.status == filtroAtual }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstanteUiState.Carregando)

    init {
        viewModelScope.launch { repositorio.carregarEstante() }
    }

    fun filtrar(status: Status?) {
        _filtro.value = status
    }
}
