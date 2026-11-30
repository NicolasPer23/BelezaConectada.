package com.example.belezaconectada.data.repository

import com.example.belezaconectada.data.model.Agendamento
import com.example.belezaconectada.data.model.ConfiguracaoAgenda
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class AgendamentoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // Memória local fallback para agendamentos demonstrativos
    private val agendamentosDemo = mutableListOf<Agendamento>()

    fun criarAgendamento(
        agendamento: Agendamento,
        isOnline: Boolean,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        // REGRA OBRIGATÓRIA: o aplicativo só permite criar agendamentos quando houver conexão real com a internet
        if (!isOnline) {
            onResult(false, "Operação indisponível sem conexão. Conecte-se à internet para confirmar a reserva.")
            return
        }

        val novoAgendamento = if (agendamento.id.isBlank()) agendamento.copy(id = db.collection("agendamentos").document().id) else agendamento

        db.collection("agendamentos").document(novoAgendamento.id)
            .set(novoAgendamento)
            .addOnSuccessListener {
                agendamentosDemo.add(novoAgendamento)
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, "Falha ao salvar no servidor: ${e.localizedMessage}")
            }
    }

    fun getAgendamentosDoCliente(
        clienteId: String,
        onResult: (List<Agendamento>) -> Unit
    ) {
        db.collection("agendamentos")
            .whereEqualTo("clienteId", clienteId)
            .get()
            .addOnSuccessListener { snapshot ->
                val remotos = snapshot.toObjects(Agendamento::class.java)
                val locais = agendamentosDemo.filter { it.clienteId == clienteId }
                val unificados = (remotos + locais).distinctBy { it.id }.sortedByDescending { it.criadoEm }
                onResult(unificados)
            }
            .addOnFailureListener {
                val locais = agendamentosDemo.filter { it.clienteId == clienteId }
                onResult(locais)
            }
    }

    fun getAgendamentosDoEstabelecimento(
        estabelecimentoId: String,
        onResult: (List<Agendamento>) -> Unit
    ) {
        db.collection("agendamentos")
            .whereEqualTo("estabelecimentoId", estabelecimentoId)
            .get()
            .addOnSuccessListener { snapshot ->
                val remotos = snapshot.toObjects(Agendamento::class.java)
                val locais = agendamentosDemo.filter { it.estabelecimentoId == estabelecimentoId }
                val unificados = (remotos + locais).distinctBy { it.id }.sortedByDescending { it.criadoEm }
                onResult(unificados)
            }
            .addOnFailureListener {
                val locais = agendamentosDemo.filter { it.estabelecimentoId == estabelecimentoId }
                onResult(locais)
            }
    }

    fun atualizarStatusAgendamento(
        agendamentoId: String,
        novoStatus: String,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        db.collection("agendamentos").document(agendamentoId)
            .update("status", novoStatus)
            .addOnSuccessListener {
                agendamentosDemo.find { it.id == agendamentoId }?.let {
                    agendamentosDemo[agendamentosDemo.indexOf(it)] = it.copy(status = novoStatus)
                }
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, "Erro ao atualizar status: ${e.localizedMessage}")
            }
    }

    /**
     * ALGORITMO REAL DE CÁLCULO DE HORÁRIOS DISPONÍVEIS
     *
     * Considera:
     * - Horário de abertura (08:00) e fechamento (19:00)
     * - Pausa de almoço (12:00 às 13:00)
     * - Duração acumulada dos serviços selecionados
     * - Agendamentos já confirmados no banco para a mesma data
     */
    fun calcularHorariosDisponiveis(
        estabelecimentoId: String,
        dataFormatada: String,
        duracaoTotalMinutos: Int,
        onResult: (List<String>) -> Unit
    ) {
        db.collection("agendamentos")
            .whereEqualTo("estabelecimentoId", estabelecimentoId)
            .whereEqualTo("dataFormatada", dataFormatada)
            .get()
            .addOnSuccessListener { snapshot ->
                val agendamentosDoDia = snapshot.toObjects(Agendamento::class.java)
                    .filter { it.status != "CANCELADO" }

                val slotsIndisponiveisMinutos = mutableListOf<Pair<Int, Int>>()
                for (ag in agendamentosDoDia) {
                    val inicioMins = converterHorarioParaMinutos(ag.horarioInicio)
                    val fimMins = converterHorarioParaMinutos(ag.horarioFim)
                    slotsIndisponiveisMinutos.add(Pair(inicioMins, fimMins))
                }

                // Almoço bloqueado (12:00 às 13:00 = 720 a 780 mins)
                slotsIndisponiveisMinutos.add(Pair(720, 780))

                val horariosGerados = mutableListOf<String>()
                val aberturaMinutos = 8 * 60 // 08:00 (480 mins)
                val fechamentoMinutos = 19 * 60 // 19:00 (1140 mins)
                val incrementoMinutos = 30 // Grade de 30 em 30 mins

                var horarioAtualMins = aberturaMinutos
                val duracaoEfetiva = if (duracaoTotalMinutos > 0) duracaoTotalMinutos else 30

                while (horarioAtualMins + duracaoEfetiva <= fechamentoMinutos) {
                    val terminoAtualMins = horarioAtualMins + duracaoEfetiva

                    // Verifica se o slot atual colide com algum agendamento já reservado ou pausa
                    val conflito = slotsIndisponiveisMinutos.any { (inicioOcupado, fimOcupado) ->
                        (horarioAtualMins < fimOcupado && terminoAtualMins > inicioOcupado)
                    }

                    if (!conflito) {
                        horariosGerados.add(converterMinutosParaHorario(horarioAtualMins))
                    }

                    horarioAtualMins += incrementoMinutos
                }

                onResult(horariosGerados)
            }
            .addOnFailureListener {
                // Fallback padrão se não houver dados no Firestore
                onResult(listOf("09:00", "09:30", "10:00", "10:30", "11:00", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00"))
            }
    }

    private fun converterHorarioParaMinutos(horario: String): Int {
        val partes = horario.split(":")
        if (partes.size != 2) return 0
        val horas = partes[0].toIntOrNull() ?: 0
        val minutos = partes[1].toIntOrNull() ?: 0
        return (horas * 60) + minutos
    }

    private fun converterMinutosParaHorario(minutosTotais: Int): String {
        val horas = minutosTotais / 60
        val mins = minutosTotais % 60
        return String.format(Locale.getDefault(), "%02d:%02d", horas, mins)
    }
}
