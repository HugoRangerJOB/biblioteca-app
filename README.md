# Minha Biblioteca

Aplicativo Android em Jetpack Compose para buscar livros na Open Library, ver os detalhes de cada um e organizar uma estante pessoal (Quero ler, Lendo, Lido). A estante fica salva no aparelho e continua lá depois de fechar o app.

## Telas

1. **Buscar livros**: campo de busca e lista de resultados (`LazyColumn`), com estados de carregando, erro, lista vazia e sucesso.
2. **Detalhes**: capa, autor, ano e descrição do livro (carregada em uma segunda chamada à API), mais a escolha do status na estante.
3. **Minha estante**: livros salvos, com filtro por status.

## Pré-requisitos

- Android Studio (versão recente, com suporte ao Android Gradle Plugin 9)
- JDK 11 ou superior (já vem com o Android Studio)
- Um emulador ou celular com Android 7.0 (API 24) ou superior
- Conexão com a internet (a busca usa a API pública da Open Library)

## Como rodar

1. Clone o repositório e abra a pasta no Android Studio (**File > Open**).
2. Espere o **Gradle Sync** terminar.
3. Escolha um emulador ou dispositivo no topo e clique em **Run** (▶).

O app **não usa chaves de API nem senhas**. A Open Library é pública e não exige cadastro, então não existe arquivo de segredos neste projeto.

## Arquitetura

- **Uma única `Activity`** (`MainActivity`) com toda a interface em Compose.
- **Navigation 3**: rotas `@Serializable` (`Busca`, `Estante`, `Detalhe(livro)`) e uma back stack controlada pelo app.
- **MVVM**: cada tela tem um `ViewModel` que expõe um `StateFlow` com o estado da tela, lido na interface com `collectAsStateWithLifecycle`.
- **Repository** (`LivroRepository`): concentra a chamada à API e a leitura/gravação da estante.
- **Coroutines**: as chamadas de rede e de arquivo rodam em `Dispatchers.IO`, dentro do `viewModelScope` (são canceladas junto com a tela).
- **kotlinx.serialization**: lê o JSON da Open Library, salva a estante em `estante.json` e serializa as rotas de navegação.

## Bibliotecas externas

| Biblioteca | Para que serve |
|---|---|
| Jetpack Compose + Material 3 | Interface do app |
| Navigation 3 | Navegação entre as telas |
| Lifecycle ViewModel (Compose e Navigation 3) | Estado das telas, mantido na rotação |
| kotlinx.serialization (JSON) | Converter JSON em objetos e objetos em JSON |
| Coil 3 | Carregar as imagens das capas pela internet |

## Dados e privacidade

O app só envia à Open Library o texto digitado na busca. Nenhum dado pessoal é coletado e nada é registrado no Logcat.
