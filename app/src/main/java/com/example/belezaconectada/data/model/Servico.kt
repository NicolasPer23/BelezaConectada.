package com.example.belezaconectada.data.model

/**
 * Representa um serviço oferecido por um estabelecimento.
 *
 * @param id Identificador único do serviço
 * @param estabelecimentoId ID do estabelecimento proprietário
 * @param nome Nome do serviço (ex: "Corte Feminino com Escova")
 * @param descricao Descrição detalhada do serviço
 * @param categoria Categoria principal (ex: "Cabelo", "Unhas", "Estética")
 * @param preco Valor monetário em Reais (R$)
 * @param duracaoMinutos Duração estimada do atendimento em minutos
 * @param profissionalId ID do profissional padrão responsável (opcional)
 * @param profissionalNome Nome do profissional padrão responsável (opcional)
 * @param imagemUrl URL ou URI da fotografia do serviço
 * @param ativo Define se o serviço está visível para agendamento
 */
data class Servico(
    val id: String = "",
    val estabelecimentoId: String = "",
    val nome: String = "",
    val descricao: String = "",
    val categoria: String = "",
    val preco: Double = 0.0,
    val duracaoMinutos: Int = 30,
    val profissionalId: String = "",
    val profissionalNome: String = "",
    val imagemUrl: String = "",
    val ativo: Boolean = true
)
