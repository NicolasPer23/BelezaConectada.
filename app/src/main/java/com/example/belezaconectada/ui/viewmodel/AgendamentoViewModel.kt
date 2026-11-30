package com.example.belezaconectada.ui.viewmodel

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.belezaconectada.data.model.Agendamento
import com.example.belezaconectada.data.model.Profissional
import com.example.belezaconectada.data.model.Servico
import com.example.belezaconectada.data.repository.AgendamentoRepository
import com.example.belezaconectada.data.repository.ServicoRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AgendamentoViewModel(
    private val servicoRepository: ServicoRepository = ServicoRepository(),
    private val agendamentoRepository: AgendamentoRepository = AgendamentoRepository()
) : ViewModel() {

    // Lista de serviços disponíveis do estabelecimento
    var servicosDoEstabelecimento by mutableStateOf<List<Servico>>(emptyList())
        private set

    // Lista reativa dos serviços selecionados pelo cliente para o agendamento
    val servicosSelecionados = mutableStateListOf<Servico>()

    // Cálculo automático do valor total acumulado dos serviços selecionados
    val valorTotal by derivedStateOf {
        servicosSelecionados.sumOf { it.preco }
    }

    // Cálculo automático da duração total em minutos
    val duracaoTotalMinutos by derivedStateOf {
        servicosSelecionados.sumOf { it.duracaoMinutos }
    }

    // Profissionais disponíveis
    val listaProfissionais = listOf(
        Profissional("p1", "1", "Ana Silva", "Especialista em Cortes e Coloração"),
        Profissional("p2", "1", "Carla Dias", "Especialista em Penteados e Tratamentos"),
        Profissional("p3", "2", "Beatriz Lima", "Designer de Unhas em Gel"),
        Profissional("p4", "3", "Carlos Barbeiro", "Mestre Barbeiro e Degradê"),
        Profissional("p5", "4", "Dra. Juliana", "Esteticista Facial")
    )

    var profissionalSelecionado by mutableStateOf<Profissional?>(null)
    var dataSelecionadaFormatada by mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    var horarioSelecionado by mutableStateOf("")
    var horariosDisponiveis by mutableStateOf<List<String>>(emptyList())
        private set

    var carregandoHorarios by mutableStateOf(false)
    var carregandoAgendamento by mutableStateOf(false)
    var mensagemErro by mutableStateOf("")
    var agendamentoSucesso by mutableStateOf(false)

    // Agendamentos do cliente
    var meusAgendamentos by mutableStateOf<List<Agendamento>>(emptyList())
        private set

    fun carregarServicos(estabelecimentoId: String) {
        servicoRepository.getServicosDoEstabelecimento(estabelecimentoId) { lista ->
            servicosDoEstabelecimento = lista.filter { it.ativo }
        }
    }

    fun alternarSelecaoServico(servico: Servico) {
        val existente = servicosSelecionados.find { it.id == servico.id }
        if (existente != null) {
            servicosSelecionados.remove(existente)
        } else {
            servicosSelecionados.add(servico)
        }
        carregarHorariosDisponiveis(servico.estabelecimentoId)
    }

    fun carregarHorariosDisponiveis(estabelecimentoId: String) {
        if (estabelecimentoId.isBlank()) return
        carregandoHorarios = true
        agendamentoRepository.calcularHorariosDisponiveis(
            estabelecimentoId = estabelecimentoId,
            dataFormatada = dataSelecionadaFormatada,
            duracaoTotalMinutos = duracaoTotalMinutos
        ) { listaHorarios ->
            carregandoHorarios = false
            horariosDisponiveis = listaHorarios
            if (horariosDisponiveis.isNotEmpty() && !horariosDisponiveis.contains(horarioSelecionado)) {
                horarioSelecionado = horariosDisponiveis.first()
            }
        }
    }

    fun confirmarAgendamento(
        clienteId: String,
        clienteNome: String,
        clienteTelefone: String,
        estabelecimentoId: String,
        estabelecimentoNome: String,
        isOnline: Boolean,
        onSucesso: () -> Unit
    ) {
        if (servicosSelecionados.isEmpty()) {
            mensagemErro = "Por favor, selecione ao menos um serviço para agendar."
            return
        }
        if (horarioSelecionado.isBlank()) {
            mensagemErro = "Por favor, selecione um horário disponível."
            return
        }

        // REGRA OBRIGATÓRIA: Bloqueio offline com mensagem explicativa se sem internet
        if (!isOnline) {
            mensagemErro = "Você está sem conexão com a internet. Conecte-se para confirmar o agendamento."
            return
        }

        carregandoAgendamento = true
        mensagemErro = ""

        // Proteção Anti-Spam: Verifica se o cliente já possui reserva ativa para este horário
        agendamentoRepository.verificarAgendamentoDuplicado(
            clienteId = clienteId,
            estabelecimentoId = estabelecimentoId,
            dataFormatada = dataSelecionadaFormatada,
            horarioInicio = horarioSelecionado
        ) { isDuplicado ->
            if (isDuplicado) {
                carregandoAgendamento = false
                mensagemErro = "Você já possui um agendamento ativo para este serviço. Consulte seus agendamentos para visualizar os detalhes."
                return@verificarAgendamentoDuplicado
            }

            val partesInicio = horarioSelecionado.split(":")
            val minsInicio = ((partesInicio.getOrNull(0)?.toIntOrNull() ?: 8) * 60) + (partesInicio.getOrNull(1)?.toIntOrNull() ?: 0)
            val minsFim = minsInicio + duracaoTotalMinutos
            val horarioFimCalc = String.format(Locale.getDefault(), "%02d:%02d", minsFim / 60, minsFim % 60)

            val novoAgendamento = Agendamento(
                clienteId = clienteId,
                clienteNome = clienteNome,
                clienteTelefone = clienteTelefone,
                estabelecimentoId = estabelecimentoId,
                estabelecimentoNome = estabelecimentoNome,
                servicos = servicosSelecionados.toList(),
                profissionalId = profissionalSelecionado?.id ?: "p1",
                profissionalNome = profissionalSelecionado?.nome ?: "Profissional Padrão",
                dataFormatada = dataSelecionadaFormatada,
                horarioInicio = horarioSelecionado,
                horarioFim = horarioFimCalc,
                duracaoTotalMinutos = duracaoTotalMinutos,
                valorTotal = valorTotal,
                status = "CONFIRMADO"
            )

            agendamentoRepository.criarAgendamento(novoAgendamento, isOnline) { sucesso, erro ->
                carregandoAgendamento = false
                if (sucesso) {
                    agendamentoSucesso = true
                    servicosSelecionados.clear()
                    mensagemErro = ""
                    onSucesso()
                } else {
                    mensagemErro = erro ?: "Erro ao confirmar agendamento."
                }
            }
        }
    }

    fun carregarMeusAgendamentos(clienteId: String) {
        agendamentoRepository.getAgendamentosDoCliente(clienteId) { lista ->
            meusAgendamentos = lista
        }
    }

    fun cancelarAgendamento(agendamentoId: String, clienteId: String) {
        agendamentoRepository.atualizarStatusAgendamento(agendamentoId, "CANCELADO") { sucesso, _ ->
            if (sucesso) {
                carregarMeusAgendamentos(clienteId)
            }
        }
    }
}
