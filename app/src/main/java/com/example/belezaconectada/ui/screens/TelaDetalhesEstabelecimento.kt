package com.example.belezaconectada.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.ui.viewmodel.AgendamentoViewModel
import com.example.belezaconectada.ui.viewmodel.ExplorarViewModel

@Composable
fun TelaDetalhesEstabelecimento(
    estabelecimento: Estabelecimento,
    agendamentoViewModel: AgendamentoViewModel,
    explorarViewModel: ExplorarViewModel? = null,
    uid: String = "",
    onVoltar: () -> Unit,
    onAvancarAgendamento: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(estabelecimento.id) {
        agendamentoViewModel.carregarServicos(estabelecimento.id)
    }

    var imagemAmpliada by remember { mutableStateOf<String?>(null) }
    var isFav by remember { mutableStateOf(explorarViewModel?.isFavorito(estabelecimento.id) == true) }

    val servicos = agendamentoViewModel.servicosDoEstabelecimento
    val selecionados = agendamentoViewModel.servicosSelecionados
    val valorTotal = agendamentoViewModel.valorTotal
    val duracaoTotal = agendamentoViewModel.duracaoTotalMinutos

    val fotosPortfolio = estabelecimento.portfolioImagens.ifEmpty {
        listOf(
            "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=800",
            "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=800",
            "https://images.unsplash.com/photo-1562322140-8baeececf3df?w=800"
        )
    }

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
                            Text("Avançar para Data", color = Color.White, fontWeight = FontWeight.Bold)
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
        ) {
            // Header com Foto da Fachada
            item {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                    if (estabelecimento.imagemUrl.isNotEmpty()) {
                        AsyncImage(
                            model = estabelecimento.imagemUrl,
                            contentDescription = "Fachada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF8E4772)))
                    }

                    // Botões do Topo sobre a capa
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(onClick = onVoltar) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF2D2D2D))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Confira o salão ${estabelecimento.nome} no Beleza Conectada!")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Estabelecimento"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Compartilhar", tint = Color(0xFF2D2D2D))
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(onClick = {
                                    explorarViewModel?.alternarFavorito(uid, estabelecimento.id)
                                    isFav = !isFav
                                }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favoritar",
                                        tint = if (isFav) Color.Red else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card de Identidade do Estabelecimento
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (estabelecimento.logoUrl.isNotEmpty()) {
                                Card(shape = CircleShape, modifier = Modifier.size(56.dp)) {
                                    AsyncImage(
                                        model = estabelecimento.logoUrl,
                                        contentDescription = "Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = estabelecimento.nome,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2D2D2D)
                                )
                                Text(
                                    text = "${estabelecimento.subcategoria} • ${estabelecimento.distancia}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${estabelecimento.avaliacao} (${estabelecimento.avaliacoesCount} avaliações)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(color = Color(0xFFFFF0F5), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = estabelecimento.status,
                                    color = Color(0xFF8E4772),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (estabelecimento.enderecoCompleto.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(estabelecimento.enderecoCompleto, fontSize = 12.sp, color = Color.DarkGray)
                            }
                        }

                        // Botão WhatsApp Comercial
                        if (estabelecimento.whatsappComercial.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    val numLimpo = estabelecimento.whatsappComercial.filter { it.isDigit() }
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=55$numLimpo"))
                                    try { context.startActivity(intent) } catch (_: Exception) {
                                        Toast.makeText(context, "Não foi possível abrir o WhatsApp.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(42.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Falar no WhatsApp Comercial", color = Color(0xFF8E4772), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Sobre o Estabelecimento
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text("Sobre o Estabelecimento", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = estabelecimento.descricao.ifBlank { "Atendimento profissional com horários flexíveis e estrutura moderna." },
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 18.sp
                    )
                }
            }

            // Galeria de Portfólio
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text("Portfólio e Trabalhos Realizados", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(fotosPortfolio) { fotoUrl ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .size(110.dp)
                                    .clickable { imagemAmpliada = fotoUrl }
                            ) {
                                AsyncImage(
                                    model = fotoUrl,
                                    contentDescription = "Foto Portfólio",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Serviços Disponíveis
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text("Serviços Disponíveis para Agendamento", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                    Text("Selecione um ou mais serviços desejados:", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (servicos.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum serviço cadastrado no momento.",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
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
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                            .clickable {
                                agendamentoViewModel.alternarSelecaoServico(servico)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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

    if (imagemAmpliada != null) {
        AlertDialog(
            onDismissRequest = { imagemAmpliada = null },
            text = {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(280.dp)
                ) {
                    AsyncImage(
                        model = imagemAmpliada,
                        contentDescription = "Foto Ampliada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { imagemAmpliada = null }) {
                    Text("Fechar", color = Color(0xFF8E4772), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
