package com.example.biblioteca.telas

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioteca.dados.Livro
import com.example.biblioteca.dados.Status

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstanteTela(
    viewModel: EstanteViewModel,
    aoAbrirDetalhe: (Livro) -> Unit,
    aoVoltar: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minha estante") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                FilterChip(
                    selected = filtro == null,
                    onClick = { viewModel.filtrar(null) },
                    label = { Text("Todos") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                Status.entries.forEach { opcao ->
                    FilterChip(
                        selected = filtro == opcao,
                        onClick = { viewModel.filtrar(opcao) },
                        label = { Text(opcao.texto) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            when (val atual = estado) {
                EstanteUiState.Carregando -> Carregando()
                EstanteUiState.Vazia -> Mensagem(
                    "Sua estante está vazia. Busque um livro e escolha um status para ele."
                )
                is EstanteUiState.Conteudo -> {
                    if (atual.itens.isEmpty()) {
                        Mensagem("Nenhum livro com esse status.")
                    } else {
                        LazyColumn {
                            items(atual.itens, key = { it.livro.chave }) { salvo ->
                                ItemLivro(livro = salvo.livro, status = salvo.status) {
                                    aoAbrirDetalhe(salvo.livro)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
