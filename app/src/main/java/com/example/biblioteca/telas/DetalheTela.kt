package com.example.biblioteca.telas

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.biblioteca.dados.Status

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheTela(viewModel: DetalheViewModel, aoVoltar: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val livro = viewModel.livro

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row {
                CapaLivro(livro, Modifier.size(width = 120.dp, height = 180.dp))
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = livro.titulo, style = MaterialTheme.typography.headlineSmall)
                    livro.autores?.let { autores ->
                        Text(text = autores, style = MaterialTheme.typography.bodyLarge)
                    }
                    livro.ano?.let { ano ->
                        Text(
                            text = "Primeira publicação: $ano",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Minha estante", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Status.entries.forEach { opcao ->
                    FilterChip(
                        selected = estado.status == opcao,
                        onClick = { viewModel.definirStatus(opcao) },
                        label = { Text(opcao.texto) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            if (estado.status != null) {
                TextButton(onClick = viewModel::removerDaEstante) {
                    Text("Remover da estante")
                }
            }
            if (estado.erroAoSalvar) {
                Text(
                    text = "Não foi possível salvar na estante. Tente novamente.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(24.dp))
            Text("Descrição", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            when (val descricao = estado.descricao) {
                DescricaoState.Carregando -> CircularProgressIndicator(
                    modifier = Modifier.semantics { contentDescription = "Carregando descrição" }
                )
                is DescricaoState.Erro -> {
                    Text(descricao.mensagem)
                    Button(onClick = viewModel::carregarDescricao) { Text("Tentar novamente") }
                }
                is DescricaoState.Sucesso -> Text(
                    text = descricao.texto ?: "Este livro não tem descrição cadastrada.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
