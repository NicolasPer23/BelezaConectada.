package com.example.belezaconectada.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.belezaconectada.ui.viewmodel.AuthViewModel

@Composable
fun TelaCadastroParceiroWizard(
    authViewModel: AuthViewModel,
    onSucesso: () -> Unit,
    onVoltar: () -> Unit
) {
    val context = LocalContext.current
    var etapaAtual by remember { mutableIntStateOf(1) }
    val totalEtapas = 6
    val scrollState = rememberScrollState()

    // Etapa 1: Dados do Responsável
    var nomeResponsavel by remember { mutableStateOf("") }
    var emailResponsavel by remember { mutableStateOf("") }
    var telefoneResponsavel by remember { mutableStateOf("") }
    var senhaResponsavel by remember { mutableStateOf("") }
    var confirmarSenhaResponsavel by remember { mutableStateOf("") }

    // Etapa 2: Informações do Estabelecimento
    var nomeComercial by remember { mutableStateOf("") }
    var categoriaComercial by remember { mutableStateOf("Cabelos") }
    var quantidadeFuncionarios by remember { mutableStateOf("1") }
    var descricaoComercial by remember { mutableStateOf("") }
    var whatsappComercial by remember { mutableStateOf("") }

    // Etapa 3: Localização
    var cep by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("SP") }
    var cidade by remember { mutableStateOf("São Paulo") }
    var bairro by remember { mutableStateOf("") }
    var rua by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }

    // Efeito de busca automática de CEP ViaCEP/BrasilAPI
    LaunchedEffect(cep) {
        val cepLimpo = cep.filter { it.isDigit() }
        if (cepLimpo.length == 8 && etapaAtual == 3) {
            authViewModel.cep = cepLimpo
            authViewModel.consultarCepSeValido { msg ->
                Toast.makeText(context, "Endereço localizado pelo CEP!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Etapa 4: Identidade Visual
    var logoUrl by remember { mutableStateOf("") }
    var capaUrl by remember { mutableStateOf("") }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { logoUrl = it.toString() }
    }

    val capaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { capaUrl = it.toString() }
    }

    // Etapa 5: Primeiros Serviços
    var nomeServico by remember { mutableStateOf("") }
    var precoServico by remember { mutableStateOf("") }
    var duracaoServico by remember { mutableStateOf("30") }

    // Etapa 6: Horários
    var horarioAbertura by remember { mutableStateOf("08:00") }
    var horarioFechamento by remember { mutableStateOf("19:00") }
    var carregandoCadastro by remember { mutableStateOf(false) }
    var mensagemErroLocal by remember { mutableStateOf("") }

    val categoriasDisponiveis = listOf("Cabelos", "Barbearia", "Unhas", "Estética & Massagem", "Pet Shop", "Outros")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
            .verticalScroll(scrollState)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {
                if (etapaAtual > 1) etapaAtual-- else onVoltar()
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF8E4772))
            }

            Surface(
                color = Color(0xFFFFF0F5),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Etapa $etapaAtual de $totalEtapas",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8E4772),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Barra de Progresso do Wizard
        LinearProgressIndicator(
            progress = { etapaAtual.toFloat() / totalEtapas.toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = Color(0xFF8E4772),
            trackColor = Color(0xFFEEEEEE)
        )

        Spacer(modifier = Modifier.height(20.dp))

        when (etapaAtual) {
            1 -> {
                Text("Etapa 1: Criar Conta de Responsável", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Informe seus dados pessoais de acesso para criar a conta do parceiro.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nomeResponsavel,
                    onValueChange = { nomeResponsavel = it },
                    label = { Text("Nome Completo do Responsável") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = emailResponsavel,
                    onValueChange = { emailResponsavel = it },
                    label = { Text("E-mail Comercial") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = telefoneResponsavel,
                    onValueChange = { telefoneResponsavel = it },
                    label = { Text("Telefone / WhatsApp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = senhaResponsavel,
                    onValueChange = { senhaResponsavel = it },
                    label = { Text("Senha (8+ caracteres, com maiúscula e número)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirmarSenhaResponsavel,
                    onValueChange = { confirmarSenhaResponsavel = it },
                    label = { Text("Confirmar Senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            2 -> {
                Text("Etapa 2: Informações do Estabelecimento", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Preencha o perfil comercial que será exibido aos seus clientes.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nomeComercial,
                    onValueChange = { nomeComercial = it },
                    label = { Text("Nome Comercial do Salão / Estúdio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Quantos funcionários trabalham neste estabelecimento?", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = quantidadeFuncionarios,
                    onValueChange = { quantidadeFuncionarios = it },
                    label = { Text("Número de Funcionários / Profissionais") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Categoria Principal:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoriasDisponiveis.take(3).forEach { cat ->
                        FilterChip(
                            selected = categoriaComercial == cat,
                            onClick = { categoriaComercial = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8E4772), selectedLabelColor = Color.White)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categoriasDisponiveis.drop(3).forEach { cat ->
                        FilterChip(
                            selected = categoriaComercial == cat,
                            onClick = { categoriaComercial = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8E4772), selectedLabelColor = Color.White)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = descricaoComercial,
                    onValueChange = { descricaoComercial = it },
                    label = { Text("Sobre o Estabelecimento / Especialidades") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = whatsappComercial,
                    onValueChange = { whatsappComercial = it },
                    label = { Text("WhatsApp Comercial para Contato") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            3 -> {
                Text("Etapa 3: Localização do Estabelecimento", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Informe o CEP para autopreencher o endereço comercial.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = cep,
                    onValueChange = { cep = it },
                    label = { Text("CEP do Endereço (8 dígitos)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                        if (authViewModel.buscandoCep) {
                            CircularProgressIndicator(color = Color(0xFF8E4772), modifier = Modifier.size(20.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rua,
                        onValueChange = { rua = it },
                        label = { Text("Rua / Avenida") },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = numero,
                        onValueChange = { numero = it },
                        label = { Text("Número") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bairro,
                    onValueChange = { bairro = it },
                    label = { Text("Bairro") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cidade,
                        onValueChange = { cidade = it },
                        label = { Text("Cidade") },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = estado,
                        onValueChange = { estado = it },
                        label = { Text("UF") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            4 -> {
                Text("Etapa 4: Identidade Visual e Fotos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Selecione fotos da galeria ou insira URLs da fachada e logomarca.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Foto da Fachada / Capa:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { capaPickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Selecionar Foto da Fachada na Galeria", color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (capaUrl.isNotBlank()) {
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(140.dp)) {
                        AsyncImage(model = capaUrl, contentDescription = "Prévia Fachada", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Logomarca do Salão:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { logoPickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Selecionar Logomarca na Galeria", color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (logoUrl.isNotBlank()) {
                    Card(shape = CircleShape, modifier = Modifier.size(70.dp).align(Alignment.CenterHorizontally)) {
                        AsyncImage(model = logoUrl, contentDescription = "Prévia Logo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            5 -> {
                Text("Etapa 5: Cadastrar Primeiro Serviço", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Adicione seu primeiro serviço. Você poderá adicionar mais no painel posteriormente.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nomeServico,
                    onValueChange = { nomeServico = it },
                    label = { Text("Nome do Serviço (ex: Corte Feminino & Escova)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precoServico,
                        onValueChange = { precoServico = it },
                        label = { Text("Preço (R$)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duracaoServico,
                        onValueChange = { duracaoServico = it },
                        label = { Text("Duração (mins)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            6 -> {
                Text("Etapa 6: Horários & Resumo do Cadastro", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Text("Revise as informações e configure seu horário de atendimento.", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resumo das Informações", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Responsável: $nomeResponsavel", fontSize = 12.sp)
                        Text("• Salão: $nomeComercial ($categoriaComercial)", fontSize = 12.sp)
                        Text("• Funcionários: $quantidadeFuncionarios pessoa(s)", fontSize = 12.sp)
                        Text("• Endereço: $rua, $numero - $bairro, $cidade/$estado", fontSize = 12.sp)
                        Text("• Contato: $whatsappComercial", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = horarioAbertura,
                        onValueChange = { horarioAbertura = it },
                        label = { Text("Abertura") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = horarioFechamento,
                        onValueChange = { horarioFechamento = it },
                        label = { Text("Fechamento") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (mensagemErroLocal.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(mensagemErroLocal, color = Color.Red, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                mensagemErroLocal = ""
                when (etapaAtual) {
                    1 -> {
                        if (nomeResponsavel.isBlank() || emailResponsavel.isBlank() || senhaResponsavel.isBlank()) {
                            mensagemErroLocal = "Por favor, preencha os campos obrigatórios."
                        } else if (senhaResponsavel != confirmarSenhaResponsavel) {
                            mensagemErroLocal = "As senhas não coincidem."
                        } else {
                            etapaAtual = 2
                        }
                    }
                    2 -> {
                        if (nomeComercial.isBlank()) {
                            mensagemErroLocal = "Informe o nome comercial do seu estabelecimento."
                        } else {
                            etapaAtual = 3
                        }
                    }
                    3 -> {
                        if (rua.isBlank() || cidade.isBlank()) {
                            mensagemErroLocal = "Informe a rua e a cidade do seu estabelecimento."
                        } else {
                            etapaAtual = 4
                        }
                    }
                    4 -> {
                        etapaAtual = 5
                    }
                    5 -> {
                        etapaAtual = 6
                    }
                    6 -> {
                        carregandoCadastro = true
                        authViewModel.cadastrarParceiro(
                            emailResp = emailResponsavel,
                            senhaResp = senhaResponsavel,
                            nomeResp = nomeResponsavel,
                            telefoneResp = telefoneResponsavel
                        ) { sucesso, erro ->
                            carregandoCadastro = false
                            if (sucesso) {
                                Toast.makeText(context, "Cadastro de parceiro realizado com sucesso!", Toast.LENGTH_LONG).show()
                                onSucesso()
                            } else {
                                mensagemErroLocal = erro ?: "Erro ao concluir cadastro."
                            }
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !carregandoCadastro
        ) {
            if (carregandoCadastro) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = if (etapaAtual == totalEtapas) "Concluir Cadastro de Parceiro" else "Avançar para Etapa ${etapaAtual + 1}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
