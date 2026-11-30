package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    onLoginClick: () -> Unit,
    onIrParaPainelParceiro: () -> Unit = {},
    onSair: () -> Unit
) {
    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            viewModel?.carregarPerfil(uid)
        }
    }

    val perfil = viewModel?.perfil ?: PerfilUsuario(uid = uid, nome = "Usuário")
    var nome by remember(perfil) { mutableStateOf(perfil.nome) }
    var sobrenome by remember(perfil) { mutableStateOf(perfil.sobrenome) }
    var telefone by remember(perfil) { mutableStateOf(perfil.telefone) }
    var email by remember(perfil) { mutableStateOf(perfil.email) }
    var descricao by remember(perfil) { mutableStateOf(perfil.descricao) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(80.dp).background(Color(0xFFEEEEEE), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Meu Perfil", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))

        if (!isLogado) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Você precisa estar conectado para acessar seu perfil e editar suas configurações.",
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
        } else {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Editar Informações Pessoais", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))

                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = sobrenome,
                        onValueChange = { sobrenome = it },
                        label = { Text("Sobrenome") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = telefone,
                        onValueChange = { telefone = it },
                        label = { Text("Telefone / WhatsApp") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = descricao,
                        onValueChange = { descricao = it },
                        label = { Text("Sobre Mim / Bio") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val atualizado = perfil.copy(
                                nome = nome,
                                sobrenome = sobrenome,
                                telefone = telefone,
                                email = email,
                                descricao = descricao
                            )
                            viewModel?.salvarPerfil(atualizado)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salvar Alterações de Perfil", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (viewModel?.mensagemSucesso?.isNotEmpty() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(viewModel.mensagemSucesso, color = Color(0xFF8E4772), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onIrParaPainelParceiro,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Painel do Estabelecimento Parceiro 🏢", color = Color(0xFF8E4772), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSair,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Sair da Conta", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
