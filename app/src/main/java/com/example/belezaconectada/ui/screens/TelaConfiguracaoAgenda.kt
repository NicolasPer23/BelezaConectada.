package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
fun TelaConfiguracaoAgenda(
    viewModel: EstabelecimentoViewModel,
    onVoltar: () -> Unit
) {
    var horarioAbertura by remember { mutableStateOf(viewModel.configAgenda.horarioAberturaPadrao) }
    var horarioFechamento by remember { mutableStateOf(viewModel.configAgenda.horarioFechamentoPadrao) }
    var inicioAlmoco by remember { mutableStateOf(viewModel.configAgenda.inicioAlmoco) }
    var fimAlmoco by remember { mutableStateOf(viewModel.configAgenda.fimAlmoco) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
    ) {
        IconButton(onClick = onVoltar) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("Configuração de Horários ⏰", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        Text("Defina os horários de abertura, fechamento e pausa para almoço.", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Horário de Funcionamento", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = horarioAbertura,
                        onValueChange = { horarioAbertura = it },
                        label = { Text("Abertura") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = horarioFechamento,
                        onValueChange = { horarioFechamento = it },
                        label = { Text("Fechamento") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp))

                Text("Intervalo de Almoço (Bloqueado no Calendário)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inicioAlmoco,
                        onValueChange = { inicioAlmoco = it },
                        label = { Text("Início Almoço") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fimAlmoco,
                        onValueChange = { fimAlmoco = it },
                        label = { Text("Fim Almoço") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (viewModel.mensagemSucesso.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(viewModel.mensagemSucesso, color = Color(0xFF8E4772), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.salvarConfiguracaoHorario(horarioAbertura, horarioFechamento, inicioAlmoco, fimAlmoco)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar Configurações de Agenda", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
