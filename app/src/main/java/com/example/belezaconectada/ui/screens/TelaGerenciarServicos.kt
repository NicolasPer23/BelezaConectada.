package com.example.belezaconectada.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.belezaconectada.data.model.Servico
import com.example.belezaconectada.ui.viewmodel.EstabelecimentoViewModel

@Composable
fun TelaGerenciarServicos(
    estabelecimentoId: String,
    viewModel: EstabelecimentoViewModel,
    onVoltar: () -> Unit
) {
    LaunchedEffect(estabelecimentoId) {
        viewModel.carregarServicos(estabelecimentoId)
    }

    var mostrarModalForm by remember { mutableStateOf(false) }
    var servicoEdicao by remember { mutableStateOf<Servico?>(null) }

    var nomeServico by remember { mutableStateOf("") }
    var descServico by remember { mutableStateOf("") }
    var precoServico by remember { mutableStateOf("") }
    var duracaoServico by remember { mutableStateOf("") }
    var fotoServicoUrl by remember { mutableStateOf("") }

    val fotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { fotoServicoUrl = it.toString() }
    }

    val servicos = viewModel.servicos

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    servicoEdicao = null
                    nomeServico = ""
                    descServico = ""
                    precoServico = ""
                    duracaoServico = "30"
                    fotoServicoUrl = ""
                    mostrarModalForm = true
                },
                containerColor = Color(0xFF8E4772),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo Serviço")
            }
        },
        containerColor = Color(0xFFFFF9FA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Gerenciar Serviços e Preços", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
            Text("Cadastre, edite, altere preços ou ative/desative os serviços do seu salão.", fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))

            if (servicos.isEmpty()) {
                Text("Nenhum serviço cadastrado ainda. Clique no botão + para adicionar.", color = Color.Gray, fontSize = 13.sp)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(servicos) { servico ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(servico.nome, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    if (servico.descricao.isNotEmpty()) {
                                        Text(servico.descricao, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("R$ ${String.format("%.2f", servico.preco)} • ${servico.duracaoMinutos} min", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = servico.ativo,
                                        onCheckedChange = { viewModel.alternarAtivoServico(servico, estabelecimentoId) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF8E4772))
                                    )
                                    IconButton(onClick = {
                                        servicoEdicao = servico
                                        nomeServico = servico.nome
                                        descServico = servico.descricao
                                        precoServico = servico.preco.toString()
                                        duracaoServico = servico.duracaoMinutos.toString()
                                        fotoServicoUrl = servico.imagemUrl
                                        mostrarModalForm = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Gray)
                                    }
                                    IconButton(onClick = {
                                        viewModel.excluirServico(servico.id, estabelecimentoId)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarModalForm) {
        AlertDialog(
            onDismissRequest = { mostrarModalForm = false },
            title = {
                Text(
                    text = if (servicoEdicao == null) "Novo Serviço" else "Editar Serviço",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nomeServico,
                        onValueChange = { nomeServico = it },
                        label = { Text("Nome do Serviço") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descServico,
                        onValueChange = { descServico = it },
                        label = { Text("Descrição Detalhada") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = precoServico,
                        onValueChange = { precoServico = it },
                        label = { Text("Preço (R$)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = duracaoServico,
                        onValueChange = { duracaoServico = it },
                        label = { Text("Duração (Minutos)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { fotoPickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Selecionar Foto do Serviço na Galeria", fontSize = 12.sp, color = Color.White)
                    }

                    if (fotoServicoUrl.isNotBlank()) {
                        Card(shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(90.dp)) {
                            AsyncImage(model = fotoServicoUrl, contentDescription = "Prévia Foto", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val novo = Servico(
                            id = servicoEdicao?.id ?: "",
                            estabelecimentoId = estabelecimentoId,
                            nome = nomeServico,
                            descricao = descServico,
                            categoria = "Geral",
                            preco = precoServico.toDoubleOrNull() ?: 0.0,
                            duracaoMinutos = duracaoServico.toIntOrNull() ?: 30,
                            imagemUrl = fotoServicoUrl,
                            ativo = true
                        )
                        viewModel.salvarServico(novo, estabelecimentoId)
                        mostrarModalForm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772))
                ) {
                    Text("Salvar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalForm = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}
