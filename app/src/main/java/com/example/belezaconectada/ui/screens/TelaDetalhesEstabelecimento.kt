package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.ui.viewmodel.AgendamentoViewModel

@Composable
fun TelaDetalhesEstabelecimento(
    estabelecimento: Estabelecimento,
    agendamentoViewModel: AgendamentoViewModel,
    onVoltar: () -> Unit,
    onAvancarAgendamento: () -> Unit
) {
    LaunchedEffect(estabelecimento.id) {
        agendamentoViewModel.carregarServicos(estabelecimento.id)
    }

    val servicos = agendamentoViewModel.servicosDoEstabelecimento
    val selecionados = agendamentoViewModel.servicosSelecionados
    val valorTotal = agendamentoViewModel.valorTotal
    val duracaoTotal = agendamentoViewModel.duracaoTotalMinutos

    Scaffold(
        bottomBar = {
            if (selecionados.isNotEmpty()) {
                Surface(
                    color = Color.White,
                    shadowElevation = 12.dp,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selecionados.size} serviço(s) selecionado(s)",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "R$ ${String.format("%.2f", valorTotal)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8E4772)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "• ${duracaoTotal} min",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = onAvancarAgendamento,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Avançar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFFFF9FA)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                IconButton(onClick = onVoltar) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(estabelecimento.nome, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("${estabelecimento.subcategoria} • ${estabelecimento.distancia}", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${estabelecimento.avaliacao} (${estabelecimento.avaliacoesCount} avaliações)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Selecione os Serviços Desejados:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
            }

            if (servicos.isEmpty()) {
                item {
                    Text("Nenhum serviço cadastrado no momento.", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                items(servicos) { servico ->
                    val isSelecionado = selecionados.any { it.id == servico.id }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isSelecionado) Color(0xFFFFF0F5) else Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelecionado) 3.dp else 1.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                agendamentoViewModel.alternarSelecaoServico(servico)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelecionado,
                                onCheckedChange = { agendamentoViewModel.alternarSelecaoServico(servico) },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF8E4772))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(servico.nome, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                                if (servico.descricao.isNotEmpty()) {
                                    Text(servico.descricao, fontSize = 12.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("R$ ${String.format("%.2f", servico.preco)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("• ${servico.duracaoMinutos} min", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
