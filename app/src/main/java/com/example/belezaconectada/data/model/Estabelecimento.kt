package com.example.belezaconectada.data.model

data class Estabelecimento(
    val id: String = "",
    val nome: String = "",
    val subcategoria: String = "",
    val categoria: String = "",
    val descricao: String = "",
    val tag: String = "",
    val avaliacao: String = "",
    val avaliacoesCount: String = "",
    val distancia: String = "",
    val status: String = "",
    val preco: String = "",
    var favorito: Boolean = false,
    val imagemUrl: String = "",
    val logoUrl: String = "",
    val enderecoCompleto: String = "",
    val telefoneComercial: String = "",
    val whatsappComercial: String = "",
    val instagram: String = "",
    val portfolioImagens: List<String> = emptyList()
)
