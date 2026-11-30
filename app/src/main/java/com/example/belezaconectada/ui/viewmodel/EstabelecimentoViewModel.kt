package com.example.belezaconectada.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.belezaconectada.data.model.Agendamento
import com.example.belezaconectada.data.model.ConfiguracaoAgenda
import com.example.belezaconectada.data.model.Servico
import com.example.belezaconectada.data.repository.AgendamentoRepository
import com.example.belezaconectada.data.repository.ServicoRepository

class EstabelecimentoViewModel(
    private val servicoRepository: ServicoRepository = ServicoRepository(),
    private val agendamentoRepository: AgendamentoRepository = AgendamentoRepository()
) : ViewModel() {

    var servicos by mutableStateOf<List<Servico>>(emptyList())
        private set

    var agendamentosRecebidos by mutableStateOf<List<Agendamento>>(emptyList())
        private set

    var configAgenda by mutableStateOf(ConfiguracaoAgenda())
        private set

    var mensagemSucesso by mutableStateOf("")
    var mensagemErro by mutableStateOf("")

    fun carregarServicos(estabelecimentoId: String) {
        servicoRepository.getServicosDoEstabelecimento(estabelecimentoId) { lista ->
            servicos = lista
        }
    }

    fun salvarServico(servico: Servico, estabelecimentoId: String) {
        if (servico.nome.isBlank()) {
            mensagemErro = "Informe o nome do serviço."
            return
        }
        if (servico.preco <= 0) {
            mensagemErro = "Informe um valor de preço válido maior que zero."
            return
        }

        if (servico.id.isBlank()) {
            servicoRepository.adicionarServico(servico.copy(estabelecimentoId = estabelecimentoId)) { sucesso, erro ->
                if (sucesso) {
                    mensagemSucesso = "Serviço cadastrado com sucesso!"
                    carregarServicos(estabelecimentoId)
                } else {
                    mensagemErro = erro ?: "Erro ao salvar serviço."
                }
            }
        } else {
            servicoRepository.atualizarServico(servico) { sucesso, erro ->
                if (sucesso) {
                    mensagemSucesso = "Serviço atualizado com sucesso!"
                    carregarServicos(estabelecimentoId)
                } else {
                    mensagemErro = erro ?: "Erro ao atualizar serviço."
                }
            }
        }
    }

    fun excluirServico(servicoId: String, estabelecimentoId: String) {
        servicoRepository.excluirServico(servicoId) { sucesso, _ ->
            if (sucesso) {
                mensagemSucesso = "Serviço excluído!"
                carregarServicos(estabelecimentoId)
            }
        }
    }

    fun alternarAtivoServico(servico: Servico, estabelecimentoId: String) {
        val atualizado = servico.copy(ativo = !servico.ativo)
        servicoRepository.atualizarServico(atualizado) { sucesso, _ ->
            if (sucesso) {
                carregarServicos(estabelecimentoId)
            }
        }
    }

    fun carregarAgendamentosRecebidos(estabelecimentoId: String) {
        agendamentoRepository.getAgendamentosDoEstabelecimento(estabelecimentoId) { lista ->
            agendamentosRecebidos = lista
        }
    }

    fun alterarStatusAgendamento(agendamentoId: String, novoStatus: String, estabelecimentoId: String) {
        agendamentoRepository.atualizarStatusAgendamento(agendamentoId, novoStatus) { sucesso, _ ->
            if (sucesso) {
                carregarAgendamentosRecebidos(estabelecimentoId)
            }
        }
    }

    fun salvarConfiguracaoHorario(
        abertura: String,
        fechamento: String,
        inicioAlmoco: String,
        fimAlmoco: String
    ) {
        configAgenda = configAgenda.copy(
            horarioAberturaPadrao = abertura,
            horarioFechamentoPadrao = fechamento,
            inicioAlmoco = inicioAlmoco,
            fimAlmoco = fimAlmoco
        )
        mensagemSucesso = "Configurações de horários atualizadas com sucesso!"
    }
}
