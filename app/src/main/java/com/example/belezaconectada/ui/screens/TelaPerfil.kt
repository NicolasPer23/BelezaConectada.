package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belezaconectada.data.model.PerfilUsuario
import com.example.belezaconectada.ui.viewmodel.PerfilViewModel

@Composable
fun TelaPerfil(
    uid: String = "",
    isLogado: Boolean,
    viewModel: PerfilViewModel? = null,
    onLoginClick: () -> Unit = {},
    onIrParaAgendamentos: () -> Unit = {},
    onIrParaFavoritos: () -> Unit = {},
    onIrParaPainelParceiro: () -> Unit = {},
    onSair: () -> Unit = {}
) {
    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            viewModel?.carregarPerfil(uid)
        }
    }

    val perfil = viewModel?.perfil ?: PerfilUsuario(uid = uid, nome = "Usuário", tipoPerfil = "cliente")
    var mostrarModalEditInfo by remember { mutableStateOf(false) }
    var notificacoesAtivas by remember { mutableStateOf(true) }

    var editNome by remember(perfil) { mutableStateOf(perfil.nome) }
    var editSobrenome by remember(perfil) { mutableStateOf(perfil.sobrenome) }
    var editTelefone by remember(perfil) { mutableStateOf(perfil.telefone) }
    var editBio by remember(perfil) { mutableStateOf(perfil.descricao) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
            .verticalScroll(scrollState)
    ) {
        Text("Perfil e Configurações ⚙️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        Spacer(modifier = Modifier.height(16.dp))

        if (!isLogado) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFFEEEEEE), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Acesse seu Perfil", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Entre na sua conta para gerenciar suas configurações e visualizar sua atividade.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onLoginClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Entrar ou Cadastrar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Header do Perfil
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).background(Color(0xFFFFF0F5), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(36.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = perfil.nomeCompleto.ifBlank { "${perfil.nome} ${perfil.sobrenome}".trim().ifBlank { "Usuário Cadastrado" } },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D2D2D)
                        )
                        Text(text = perfil.email, fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = if (perfil.tipoPerfil == "estabelecimento") Color(0xFFE8F5E9) else Color(0xFFFFF0F5),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (perfil.tipoPerfil == "estabelecimento") "Parceiro Estabelecimento" else "Conta Cliente",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8E4772),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Seção 1: Minha Conta
            Text("Minha Conta", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ItemOpcaoPerfil(
                        titulo = "Informações Pessoais",
                        subtitulo = "Editar nome, telefone e biografia",
                        icone = Icons.Default.Edit,
                        onClick = { mostrarModalEditInfo = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Seção 2: Atividade
            Text("Atividade", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ItemOpcaoPerfil(
                        titulo = "Meus Agendamentos",
                        subtitulo = "Consultar histórico de reservas",
                        icone = Icons.Default.DateRange,
                        onClick = onIrParaAgendamentos
                    )
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    ItemOpcaoPerfil(
                        titulo = "Estabelecimentos Favoritos",
                        subtitulo = "Salões e estéticas salvos",
                        icone = Icons.Default.Favorite,
                        onClick = onIrParaFavoritos
                    )
                }
            }

            // Seção Exclusiva para Estabelecimento Parceiro
            if (perfil.tipoPerfil == "estabelecimento") {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Gestão de Parceiro 🏢", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ItemOpcaoPerfil(
                        titulo = "Painel do Estabelecimento",
                        subtitulo = "Gerenciar serviços, horários e reservas",
                        icone = Icons.Default.Storefront,
                        onClick = onIrParaPainelParceiro
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Seção 3: Preferências & Configurações
            Text("Preferências", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Notificações de Lembretes", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("Receber avisos sobre agendamentos", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Switch(
                            checked = notificacoesAtivas,
                            onCheckedChange = { notificacoesAtivas = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF8E4772))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Seção 4: Conta e Sair
            Text("Conta", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ItemOpcaoPerfil(
                        titulo = "Sair da Conta",
                        subtitulo = "Encerrar sessão com segurança",
                        icone = Icons.Default.ExitToApp,
                        corTexto = Color.Red,
                        corIcone = Color.Red,
                        onClick = onSair
                    )
                }
            }
        }
    }

    if (mostrarModalEditInfo) {
        AlertDialog(
            onDismissRequest = { mostrarModalEditInfo = false },
            title = { Text("Editar Informações Pessoais", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editNome,
                        onValueChange = { editNome = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSobrenome,
                        onValueChange = { editSobrenome = it },
                        label = { Text("Sobrenome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTelefone,
                        onValueChange = { editTelefone = it },
                        label = { Text("Telefone / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Biografia / Sobre Mim") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val atualizado = perfil.copy(
                            nome = editNome,
                            sobrenome = editSobrenome,
                            nomeCompleto = "$editNome $editSobrenome".trim(),
                            telefone = editTelefone,
                            descricao = editBio
                        )
                        viewModel?.salvarPerfil(atualizado)
                        mostrarModalEditInfo = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772))
                ) {
                    Text("Salvar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalEditInfo = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun ItemOpcaoPerfil(
    titulo: String,
    subtitulo: String,
    icone: ImageVector,
    corTexto: Color = Color(0xFF2D2D2D),
    corIcone: Color = Color(0xFF8E4772),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(imageVector = icone, contentDescription = null, tint = corIcone, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = titulo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = corTexto)
                Text(text = subtitulo, fontSize = 11.sp, color = Color.Gray)
            }
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
    }
}
