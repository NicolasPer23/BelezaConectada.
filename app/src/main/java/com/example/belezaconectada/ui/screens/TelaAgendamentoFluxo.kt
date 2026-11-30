package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.ui.viewmodel.AgendamentoViewModel
import com.example.belezaconectada.util.rememberIsOnlineState

@Composable
fun TelaAgendamentoFluxo(
    estabelecimento: Estabelecimento,
    clienteId: String,
    clienteNome: String,
    clienteTelefone: String,
    viewModel: AgendamentoViewModel,
    onVoltar: () -> Unit,
    onSucesso: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isOnline by rememberIsOnlineState()
    var mostrarModalConfirmacao by remember { mutableStateOf(false) }

    LaunchedEffect(estabelecimento.id) {
        viewModel.carregarHorariosDisponiveis(estabelecimento.id)
    }

    val servicos = viewModel.servicosSelecionados
    val profissionais = viewModel.listaProfissionais.filter { it.estabelecimentoId == estabelecimento.id || it.estabelecimentoId == "1" }
    val horarios = viewModel.horariosDisponiveis
    val valorTotal = viewModel.valorTotal
    val duracaoTotal = viewModel.duracaoTotalMinutos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
            .verticalScroll(scrollState)
    ) {
        IconButton(onClick = onVoltar) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("Agendamento de Horário", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        Text(estabelecimento.nome, fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        // Alerta de Conexão Offline se estiver sem internet
        if (!isOnline) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Você está offline. Conecte-se à internet para confirmar sua reserva.",
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 1. Profissional Responsável
        Text("1. Escolha o Profissional:", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(profissionais) { prof ->
                val isSel = viewModel.profissionalSelecionado?.id == prof.id
                FilterChip(
                    selected = isSel,
                    onClick = { viewModel.profissionalSelecionado = prof },
                    label = { Text(prof.nome) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF8E4772),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Horários Disponíveis Sem Conflito
        Text("2. Horários Disponíveis Hoje/Amanhã:", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.carregandoHorarios) {
            CircularProgressIndicator(color = Color(0xFF8E4772), modifier = Modifier.size(28.dp))
        } else if (horarios.isEmpty()) {
            Text("Nenhum horário disponível para a duração selecionada.", color = Color.Gray, fontSize = 13.sp)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(horarios) { hr ->
                    val isSel = viewModel.horarioSelecionado == hr
                    FilterChip(
                        selected = isSel,
                        onClick = { viewModel.horarioSelecionado = hr },
                        label = { Text(hr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF8E4772),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Resumo Completo do Agendamento
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Resumo do Agendamento 📋", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(12.dp))

                Text("Serviços Selecionados:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                servicos.forEach { s ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• ${s.nome} (${s.duracaoMinutos} min)", fontSize = 12.sp, color = Color.Gray)
                        Text("R$ ${String.format("%.2f", s.preco)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Text("Profissional: ${viewModel.profissionalSelecionado?.nome ?: "Qualquer disponível"}", fontSize = 13.sp, color = Color.DarkGray)
                Text("Horário: ${viewModel.horarioSelecionado.ifBlank { "Não selecionado" }}", fontSize = 13.sp, color = Color.DarkGray)
                Text("Duração Total: $duracaoTotal min", fontSize = 13.sp, color = Color.DarkGray)

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Valor Total:", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("R$ ${String.format("%.2f", valorTotal)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                }
            }
        }

        if (viewModel.mensagemErro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(viewModel.mensagemErro, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (servicos.isEmpty()) {
                    viewModel.mensagemErro = "Selecione ao menos um serviço."
                } else if (viewModel.horarioSelecionado.isBlank()) {
                    viewModel.mensagemErro = "Selecione um horário disponível."
                } else {
                    mostrarModalConfirmacao = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
            shape = RoundedCornerShape(14.dp),
            enabled = isOnline && !viewModel.carregandoAgendamento
        ) {
            if (viewModel.carregandoAgendamento) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Agendamento Online", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (mostrarModalConfirmacao) {
        AlertDialog(
            onDismissRequest = { mostrarModalConfirmacao = false },
            title = { Text("Confirmar Agendamento 🗓️", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tem certeza de que deseja confirmar este agendamento?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Estabelecimento: ${estabelecimento.nome}", fontSize = 12.sp, color = Color.Gray)
                    Text("• Data & Horário: Hoje às ${viewModel.horarioSelecionado}", fontSize = 12.sp, color = Color.Gray)
                    Text("• Duração Total: $duracaoTotal minutos", fontSize = 12.sp, color = Color.Gray)
                    Text("• Valor Total: R$ ${String.format("%.2f", valorTotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarModalConfirmacao = false
                        viewModel.confirmarAgendamento(
                            clienteId = clienteId,
                            clienteNome = clienteNome,
                            clienteTelefone = clienteTelefone,
                            estabelecimentoId = estabelecimento.id,
                            estabelecimentoNome = estabelecimento.nome,
                            isOnline = isOnline,
                            onSucesso = onSucesso
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772))
                ) {
                    Text("Sim, Confirmar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalConfirmacao = false }) {
                    Text("Voltar", color = Color.Gray)
                }
            }
        )
    }
}
