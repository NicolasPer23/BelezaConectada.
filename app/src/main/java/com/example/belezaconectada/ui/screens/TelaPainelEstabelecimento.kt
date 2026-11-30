package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belezaconectada.ui.viewmodel.EstabelecimentoViewModel

@Composable
fun TelaPainelEstabelecimento(
    estabelecimentoId: String = "1",
    viewModel: EstabelecimentoViewModel,
    onIrParaGerenciarServicos: () -> Unit,
    onIrParaConfigurarAgenda: () -> Unit,
    onVoltar: () -> Unit
) {
    LaunchedEffect(estabelecimentoId) {
        viewModel.carregarAgendamentosRecebidos(estabelecimentoId)
    }

    var abaSelecionada by remember { mutableIntStateOf(0) }
    val agendamentos = viewModel.agendamentosRecebidos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltar) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
            }
            Text("Painel do Estabelecimento 🏢", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botões de Acesso Rápido a Configurações do Salão
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onIrParaGerenciarServicos,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Serviços & Preços", fontSize = 11.sp, color = Color(0xFF8E4772), fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onIrParaConfigurarAgenda,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Horários & Agenda", fontSize = 11.sp, color = Color(0xFF8E4772), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Agendamentos Recebidos dos Clientes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
        Spacer(modifier = Modifier.height(8.dp))

        TabRow(
            selectedTabIndex = abaSelecionada,
            containerColor = Color.Transparent,
            contentColor = Color(0xFF8E4772)
        ) {
            Tab(selected = abaSelecionada == 0, onClick = { abaSelecionada = 0 }) {
                Text("Todos", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = abaSelecionada == 1, onClick = { abaSelecionada = 1 }) {
                Text("Confirmados", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = abaSelecionada == 2, onClick = { abaSelecionada = 2 }) {
                Text("Concluídos", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val filtrados = when (abaSelecionada) {
            1 -> agendamentos.filter { it.status == "CONFIRMADO" }
            2 -> agendamentos.filter { it.status == "CONCLUIDO" }
            else -> agendamentos
        }

        if (filtrados.isEmpty()) {
            Text("Nenhum agendamento encontrado nesta categoria.", color = Color.Gray, fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtrados) { ag ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ag.clienteNome.ifBlank { "Cliente Agendado" }, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Surface(
                                    color = if (ag.status == "CONCLUIDO") Color(0xFFE8F5E9) else Color(0xFFFFF0F5),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = ag.status,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF8E4772),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text("Data: ${ag.dataFormatada} às ${ag.horarioInicio}", fontSize = 12.sp, color = Color.Gray)
                            Text("Profissional: ${ag.profissionalNome}", fontSize = 12.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Serviços (${ag.servicos.size}):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            ag.servicos.forEach { s ->
                                Text("• ${s.nome} (R$ ${String.format("%.2f", s.preco)})", fontSize = 11.sp, color = Color.Gray)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (ag.status == "CONFIRMADO") {
                                    Button(
                                        onClick = { viewModel.alterarStatusAgendamento(ag.id, "CONCLUIDO", estabelecimentoId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Marcar Concluído", fontSize = 11.sp, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = { viewModel.alterarStatusAgendamento(ag.id, "CANCELADO", estabelecimentoId) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancelar", fontSize = 11.sp, color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
