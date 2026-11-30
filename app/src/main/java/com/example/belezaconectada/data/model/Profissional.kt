package com.example.belezaconectada.data.model

/**
 * Representa um profissional que trabalha em um estabelecimento.
 */
data class Profissional(
    val id: String = "",
    val estabelecimentoId: String = "",
    val nome: String = "",
    val especialidade: String = "",
    val fotoUrl: String = "",
    val ativo: Boolean = true
)
