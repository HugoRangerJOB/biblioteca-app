package com.example.biblioteca.navegacao

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.biblioteca.BibliotecaApp
import com.example.biblioteca.telas.BuscaTela
import com.example.biblioteca.telas.BuscaViewModel
import com.example.biblioteca.telas.DetalheTela
import com.example.biblioteca.telas.DetalheViewModel
import com.example.biblioteca.telas.EstanteTela
import com.example.biblioteca.telas.EstanteViewModel

@Composable
fun AppNavegacao() {
    val backStack = rememberNavBackStack(Busca)
    val repositorio = (LocalContext.current.applicationContext as BibliotecaApp).repositorio

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Busca> {
                val viewModel: BuscaViewModel = viewModel(
                    factory = viewModelFactory { initializer { BuscaViewModel(repositorio) } }
                )
                BuscaTela(
                    viewModel = viewModel,
                    aoAbrirDetalhe = { livro -> backStack.add(Detalhe(livro)) },
                    aoAbrirEstante = { backStack.add(Estante) }
                )
            }
            entry<Estante> {
                val viewModel: EstanteViewModel = viewModel(
                    factory = viewModelFactory { initializer { EstanteViewModel(repositorio) } }
                )
                EstanteTela(
                    viewModel = viewModel,
                    aoAbrirDetalhe = { livro -> backStack.add(Detalhe(livro)) },
                    aoVoltar = { backStack.removeLastOrNull() }
                )
            }
            entry<Detalhe> { rota ->
                val viewModel: DetalheViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { DetalheViewModel(rota.livro, repositorio) }
                    }
                )
                DetalheTela(
                    viewModel = viewModel,
                    aoVoltar = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
