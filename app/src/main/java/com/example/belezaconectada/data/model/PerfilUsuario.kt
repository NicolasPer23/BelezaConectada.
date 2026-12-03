package com.example.belezaconectada.data.model

/**
 * Perfil completo do usuário (Cliente ou Estabelecimento).
 */
data class PerfilUsuario(
    val uid: String = "",
    val nome: String = "",
    val sobrenome: String = "",
    val nomeCompleto: String = "",
    val email: String = "",
    val telefone: String = "",
    val whatsapp: String = "",
    val dataNascimento: String = "",
    val genero: String = "",
    val tipoPerfil: String = "cliente", // "cliente" ou "estabelecimento"
    val cnpj: String = "",
    val cep: String = "",
    val endereco: String = "",
    val descricao: String = "",
    val categoriaPrincipal: String = "",
    val fotoUrl: String = "",
    val fotoCapaUrl: String = "",
    val instagram: String = "",
    val facebook: String = "",
    val estabelecimentoId: String = "",
    val notificacoesAtivas: Boolean = true
)
