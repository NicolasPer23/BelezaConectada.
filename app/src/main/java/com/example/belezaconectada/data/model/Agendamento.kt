package com.example.belezaconectada.data.model

/**
 * Representa uma reserva de agendamento realizada por um cliente em um estabelecimento.
 *
 * @param id Identificador único da reserva
 * @param clienteId UID do cliente
 * @param clienteNome Nome do cliente
 * @param clienteTelefone Telefone do cliente para contato
 * @param estabelecimentoId ID do salão/estabelecimento
 * @param estabelecimentoNome Nome fantasia do estabelecimento
 * @param servicos Lista dos serviços selecionados no agendamento
 * @param profissionalId ID do profissional responsável
 * @param profissionalNome Nome do profissional responsável
 * @param dataFormatada Data da reserva no formato "YYYY-MM-DD"
 * @param horarioInicio Horário de início no formato "HH:mm"
 * @param horarioFim Horário de término no formato "HH:mm"
 * @param duracaoTotalMinutos Duração acumulada de todos os serviços selecionados
 * @param valorTotal Soma dos valores monetários dos serviços selecionados
 * @param status PENDENTE, CONFIRMADO, CONCLUIDO ou CANCELADO
 * @param criadoEm Timestamp de criação em milissegundos
 */
data class Agendamento(
    val id: String = "",
    val clienteId: String = "",
    val clienteNome: String = "",
    val clienteTelefone: String = "",
    val estabelecimentoId: String = "",
    val estabelecimentoNome: String = "",
    val servicos: List<Servico> = emptyList(),
    val profissionalId: String = "",
    val profissionalNome: String = "",
    val dataFormatada: String = "",
    val horarioInicio: String = "",
    val horarioFim: String = "",
    val duracaoTotalMinutos: Int = 0,
    val valorTotal: Double = 0.0,
    val status: String = "CONFIRMADO",
    val criadoEm: Long = System.currentTimeMillis()
)

data class SlotHorario(
    val horario: String,
    val disponivel: Boolean,
    val motivo: String = ""
)
