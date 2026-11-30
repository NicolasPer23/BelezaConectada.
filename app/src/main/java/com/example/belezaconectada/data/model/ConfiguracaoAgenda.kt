package com.example.belezaconectada.data.model

/**
 * Configurações de dias e horários de funcionamento do estabelecimento.
 */
data class ConfiguracaoAgenda(
    val estabelecimentoId: String = "",
    val horarioAberturaPadrao: String = "08:00",
    val horarioFechamentoPadrao: String = "19:00",
    val inicioAlmoco: String = "12:00",
    val fimAlmoco: String = "13:00",
    val tempoIntervaloAtendimentosMinutos: Int = 10,
    val diasFuncionamento: Map<String, Boolean> = mapOf(
        "seg" to true,
        "ter" to true,
        "qua" to true,
        "qui" to true,
        "sex" to true,
        "sab" to true,
        "dom" to false
    )
)
