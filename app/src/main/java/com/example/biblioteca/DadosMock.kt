package com.example.biblioteca

object DadosMock {

    val livros = listOf(
        Livro(
            1, "Dom Casmurro", "Machado de Assis", 256,
            "Bentinho conta a sua vida e tenta descobrir se Capitu o traiu com o melhor amigo.",
            0xFF8E5A3C.toInt(), Status.LIDO, 9.0
        ),
        Livro(
            2, "O Hobbit", "J.R.R. Tolkien", 336,
            "Bilbo Bolseiro sai do conforto do Condado para ajudar um grupo de anões a recuperar um tesouro.",
            0xFF2E7D32.toInt(), Status.LENDO
        ),
        Livro(
            3, "1984", "George Orwell", 416,
            "Winston vive numa sociedade vigiada o tempo todo pelo Grande Irmão e começa a questionar o sistema.",
            0xFFB71C1C.toInt(), Status.QUERO_LER
        ),
        Livro(
            4, "O Pequeno Príncipe", "Antoine de Saint-Exupéry", 96,
            "Um piloto perdido no deserto conhece um menino que veio de outro planeta.",
            0xFF1565C0.toInt(), Status.LIDO, 10.0
        ),
        Livro(
            5, "Capitães da Areia", "Jorge Amado", 280,
            "A história de um grupo de meninos de rua que vive num trapiche abandonado em Salvador.",
            0xFFF9A825.toInt(), Status.QUERO_LER
        ),
        Livro(
            6, "A Revolução dos Bichos", "George Orwell", 152,
            "Os animais de uma fazenda expulsam o dono, mas o novo governo acaba virando outra tirania.",
            0xFF6A1B9A.toInt(), Status.QUERO_LER
        )
    )

    fun buscarPorId(id: Int): Livro? = livros.find { it.id == id }
}
