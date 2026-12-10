package com.example.biblioteca.telas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioteca.dados.Livro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscaTela(
    viewModel: BuscaViewModel,
    aoAbrirDetalhe: (Livro) -> Unit,
    aoAbrirEstante: () -> Unit
) {
    val termo by viewModel.termo.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar livros") },
                actions = {
                    TextButton(onClick = aoAbrirEstante) { Text("Minha estante") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = termo,
                onValueChange = viewModel::alterarTermo,
                label = { Text("Título ou autor") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.buscar() }),
                trailingIcon = {
                    IconButton(onClick = viewModel::buscar) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            when (val atual = estado) {
                BuscaUiState.Inicial -> Mensagem("Digite um título ou autor e toque em buscar.")
                BuscaUiState.Carregando -> Carregando()
                BuscaUiState.Vazio -> Mensagem("Nenhum livro encontrado. Tente outra busca.")
                is BuscaUiState.Erro -> MensagemComAcao(
                    texto = atual.mensagem,
                    textoBotao = "Tentar novamente",
                    aoClicar = viewModel::buscar
                )
                is BuscaUiState.Sucesso -> LazyColumn {
                    items(atual.livros, key = { it.chave }) { livro ->
                        ItemLivro(livro = livro, status = null) { aoAbrirDetalhe(livro) }
                    }
                }
            }
        }
    }
}
