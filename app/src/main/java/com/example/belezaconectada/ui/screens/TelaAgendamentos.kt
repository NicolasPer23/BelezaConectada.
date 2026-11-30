package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belezaconectada.ui.viewmodel.AgendamentoViewModel

@Composable
fun TelaAgendamentos(
    clienteId: String = "",
    isLogado: Boolean,
    viewModel: AgendamentoViewModel? = null,
    onLoginClick: () -> Unit,
    onExplorar: () -> Unit
) {
    LaunchedEffect(clienteId) {
        if (clienteId.isNotEmpty()) {
            viewModel?.carregarMeusAgendamentos(clienteId)
        }
    }

    var abaSelecionada by remember { mutableIntStateOf(0) }
    val agendamentos = viewModel?.meusAgendamentos ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
    ) {
        Text("Meus Agendamentos 🗓️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        Spacer(modifier = Modifier.height(12.dp))

        if (!isLogado) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFFEEEEEE), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Acesse seus Agendamentos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Você precisa estar conectado para visualizar seu histórico de agendamentos.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onLoginClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Entrar ou Cadastrar", color = Color.White)
                }
            }
        } else {
            TabRow(
                selectedTabIndex = abaSelecionada,
                containerColor = Color.Transparent,
                contentColor = Color(0xFF8E4772)
            ) {
                Tab(selected = abaSelecionada == 0, onClick = { abaSelecionada = 0 }) {
                    Text("Próximos", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = abaSelecionada == 1, onClick = { abaSelecionada = 1 }) {
                    Text("Concluídos", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Tab(selected = abaSelecionada == 2, onClick = { abaSelecionada = 2 }) {
                    Text("Cancelados", modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val filtrados = when (abaSelecionada) {
                0 -> agendamentos.filter { it.status == "CONFIRMADO" || it.status == "PENDENTE" }
                1 -> agendamentos.filter { it.status == "CONCLUIDO" }
                else -> agendamentos.filter { it.status == "CANCELADO" }
            }

            if (filtrados.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Nenhum agendamento encontrado nesta seção.", color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onExplorar,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explorar Serviços", color = Color(0xFF8E4772))
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtrados) { ag ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ag.estabelecimentoNome, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                                    Surface(
                                        color = if (ag.status == "CONFIRMADO") Color(0xFFE8F5E9) else Color(0xFFFFF0F5),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = ag.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8E4772),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Data: ${ag.dataFormatada} às ${ag.horarioInicio}", fontSize = 13.sp, color = Color.Gray)
                                Text("Profissional: ${ag.profissionalNome}", fontSize = 13.sp, color = Color.Gray)

                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Serviços Reservados:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                ag.servicos.forEach { s ->
                                    Text("• ${s.nome} (${s.duracaoMinutos} min) - R$ ${String.format("%.2f", s.preco)}", fontSize = 12.sp, color = Color.Gray)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Total: R$ ${String.format("%.2f", ag.valorTotal)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                                    if (ag.status == "CONFIRMADO" || ag.status == "PENDENTE") {
                                        OutlinedButton(
                                            onClick = { viewModel?.cancelarAgendamento(ag.id, clienteId) },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Cancelar", color = Color.Red, fontSize = 11.sp)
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
}
