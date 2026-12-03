package com.example.belezaconectada

import android.Manifest
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.ui.components.BotaoBarra
import com.example.belezaconectada.ui.screens.*
import com.example.belezaconectada.ui.theme.BelezaConectadaTheme
import com.example.belezaconectada.ui.viewmodel.AgendamentoViewModel
import com.example.belezaconectada.ui.viewmodel.AuthViewModel
import com.example.belezaconectada.ui.viewmodel.EstabelecimentoViewModel
import com.example.belezaconectada.ui.viewmodel.ExplorarViewModel
import com.example.belezaconectada.ui.viewmodel.PerfilViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var localizacaoAtual by mutableStateOf("Verificando localização...")
    private var gpsPermitido by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocation = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocation = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocation || coarseLocation) {
            gpsPermitido = true
            obterLocalizacaoGPS()
        } else {
            gpsPermitido = false
            localizacaoAtual = "Permissão negada. O app requer localização."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        verificarPermissaoEObterGPS()

        setContent {
            BelezaConectadaTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val explorarViewModel: ExplorarViewModel = viewModel()
                val agendamentoViewModel: AgendamentoViewModel = viewModel()
                val estabelecimentoViewModel: EstabelecimentoViewModel = viewModel()
                val perfilViewModel: PerfilViewModel = viewModel()
                val context = LocalContext.current

                var tipoPerfilState by remember { mutableStateOf("cliente") }
                var emailParaVerificar by remember { mutableStateOf("") }
                var telaAtualBarra by remember { mutableStateOf("inicio") }
                var mostrarDialogLoginRequerido by remember { mutableStateOf(false) }

                var estabelecimentoSelecionado by remember {
                    mutableStateOf(
                        Estabelecimento("1", "Studio Aura Hair & Beauty", "Salão de Beleza", "Cabelos", "Cortes e coloração", "Destaque", "4.9", "142", "1.2 km", "Aberto", "$$$", false, "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=800")
                    )
                }

                // Observa de forma reativa e contínua o estado de autenticação do Firebase
                val currentUser = authViewModel.currentUser
                val userId = currentUser?.uid ?: ""
                val isLogado = authViewModel.isUserLoggedIn()

                // Carrega dados do perfil e favoritos do usuário logado ou limpa ao deslogar
                LaunchedEffect(userId) {
                    if (userId.isNotEmpty()) {
                        perfilViewModel.carregarPerfil(userId)
                        explorarViewModel.carregarFavoritos(userId)
                    } else {
                        explorarViewModel.limparFavoritos()
                    }
                }

                val tipoPerfilAtual = perfilViewModel.perfil?.tipoPerfil?.ifBlank { tipoPerfilState } ?: tipoPerfilState

                val startDest = "inicio"

                if (mostrarDialogLoginRequerido) {
                    AlertDialog(
                        onDismissRequest = { mostrarDialogLoginRequerido = false },
                        title = {
                            Text("Login Necessário", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        },
                        text = {
                            Text(
                                "Para acessar seus Favoritos, sua Agenda ou agendar um horário, por favor entre na sua conta ou cadastre-se.",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    mostrarDialogLoginRequerido = false
                                    navController.navigate("selecao_perfil")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Entrar ou Cadastrar", color = Color.White)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogLoginRequerido = false }) {
                                Text("Cancelar", color = Color.Gray)
                            }
                        }
                    )
                }

                if (!gpsPermitido && localizacaoAtual.contains("Permissão negada")) {
                    TelaBloqueioGPS(
                        onSolicitarPermissao = { solicitarPermissoes() },
                        onContinuarAssimMesmo = {
                            gpsPermitido = true
                            localizacaoAtual = "São Paulo, SP"
                        }
                    )
                } else {
                    Scaffold(
                        bottomBar = {
                            // Exibe a barra de navegação para clientes OU quando o usuário estiver desconectado (visita)
                            if (!isLogado || tipoPerfilAtual == "cliente") {
                                Surface(color = Color.White, shadowElevation = 8.dp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        BotaoBarra("Início", Icons.Default.Home, telaAtualBarra == "inicio") {
                                            telaAtualBarra = "inicio"
                                            navController.navigate("inicio") { popUpTo("inicio") { inclusive = true } }
                                        }
                                        BotaoBarra("Explorar", Icons.Default.Search, telaAtualBarra == "explorar") {
                                            telaAtualBarra = "explorar"
                                            navController.navigate("explorar") { popUpTo("inicio") }
                                        }
                                        BotaoBarra("Favoritos", Icons.Default.Favorite, telaAtualBarra == "favoritos") {
                                            if (!isLogado) {
                                                mostrarDialogLoginRequerido = true
                                            } else {
                                                telaAtualBarra = "favoritos"
                                                navController.navigate("favoritos") { popUpTo("inicio") }
                                            }
                                        }
                                        BotaoBarra("Agenda", Icons.Default.DateRange, telaAtualBarra == "agendamentos") {
                                            if (!isLogado) {
                                                mostrarDialogLoginRequerido = true
                                            } else {
                                                telaAtualBarra = "agendamentos"
                                                navController.navigate("agendamentos") { popUpTo("inicio") }
                                            }
                                        }
                                        BotaoBarra("Perfil", Icons.Default.Person, telaAtualBarra == "perfil") {
                                            telaAtualBarra = "perfil"
                                            navController.navigate("perfil") { popUpTo("inicio") }
                                        }
                                    }
                                }
                            }
                        },
                        containerColor = Color(0xFFFFF9FA)
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startDest,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("inicio") {
                                TelaInicio(
                                    localizacaoAtual = localizacaoAtual,
                                    estabelecimentos = explorarViewModel.listaEstabelecimentos,
                                    onExp = {
                                        explorarViewModel.updateCategoriaSelecionada("")
                                        telaAtualBarra = "explorar"
                                        navController.navigate("explorar")
                                    },
                                    onCategoriaClick = { categoria ->
                                        explorarViewModel.updateCategoriaSelecionada(categoria)
                                        telaAtualBarra = "explorar"
                                        navController.navigate("explorar")
                                    },
                                    onEstabelecimentoClick = { est ->
                                        estabelecimentoSelecionado = est
                                        navController.navigate("detalhes")
                                    },
                                    onLoginClick = { navController.navigate("selecao_perfil") },
                                    isLogado = isLogado
                                )
                            }
                            composable("explorar") {
                                TelaExplorar(
                                    uid = userId,
                                    viewModel = explorarViewModel,
                                    categoriaSelecionadaParam = explorarViewModel.categoriaSelecionada,
                                    onEstabelecimentoClick = { est ->
                                        estabelecimentoSelecionado = est
                                        navController.navigate("detalhes")
                                    },
                                    onLimparFiltro = { explorarViewModel.updateCategoriaSelecionada("") }
                                )
                            }
                            composable("favoritos") {
                                TelaFavoritos(
                                    uid = userId,
                                    isLogado = isLogado,
                                    explorarViewModel = explorarViewModel,
                                    onEstabelecimentoClick = { est ->
                                        estabelecimentoSelecionado = est
                                        navController.navigate("detalhes")
                                    },
                                    onExplorar = { telaAtualBarra = "explorar"; navController.navigate("explorar") },
                                    onLoginClick = { navController.navigate("selecao_perfil") }
                                )
                            }
                            composable("agendamentos") {
                                TelaAgendamentos(
                                    clienteId = userId,
                                    isLogado = isLogado,
                                    viewModel = agendamentoViewModel,
                                    onLoginClick = { navController.navigate("selecao_perfil") },
                                    onExplorar = { telaAtualBarra = "explorar"; navController.navigate("explorar") }
                                )
                            }
                            composable("selecao_perfil") {
                                TelaSelecaoPerfil(
                                    onIrParaLoginCliente = { navController.navigate("login_cliente") },
                                    onIrParaLoginEstabelecimento = { navController.navigate("login_estabelecimento") },
                                    onIrParaCadastroParceiroWizard = { navController.navigate("cadastro_parceiro_wizard") }
                                )
                            }
                            composable("cadastro_parceiro_wizard") {
                                TelaCadastroParceiroWizard(
                                    authViewModel = authViewModel,
                                    onSucesso = {
                                        tipoPerfilState = "estabelecimento"
                                        navController.navigate("painel_estabelecimento") { popUpTo("inicio") { inclusive = true } }
                                    },
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                            composable("login_cliente") {
                                TelaLoginCadastro(
                                    titulo = "Acesso Cliente",
                                    isEstabelecimento = false,
                                    viewModel = authViewModel,
                                    onAguardandoVerificacao = { emailDigitado ->
                                        emailParaVerificar = emailDigitado
                                        tipoPerfilState = "cliente"
                                        navController.navigate("aguardando_email")
                                    },
                                    onLoginSucesso = {
                                        tipoPerfilState = "cliente"
                                        telaAtualBarra = "inicio"
                                        navController.navigate("inicio") { popUpTo("inicio") { inclusive = true } }
                                    },
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                            composable("login_estabelecimento") {
                                TelaLoginCadastro(
                                    titulo = "Acesso Estabelecimento",
                                    isEstabelecimento = true,
                                    viewModel = authViewModel,
                                    onAguardandoVerificacao = { emailDigitado ->
                                        emailParaVerificar = emailDigitado
                                        tipoPerfilState = "estabelecimento"
                                        navController.navigate("aguardando_email")
                                    },
                                    onLoginSucesso = {
                                        tipoPerfilState = "estabelecimento"
                                        navController.navigate("painel_estabelecimento") { popUpTo("inicio") { inclusive = true } }
                                    },
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                            composable("aguardando_email") {
                                TelaAguardandoEmailVerificacao(
                                    email = emailParaVerificar,
                                    viewModel = authViewModel,
                                    onVerificado = {
                                        if (tipoPerfilAtual == "cliente") {
                                            telaAtualBarra = "inicio"
                                            navController.navigate("inicio") { popUpTo("inicio") { inclusive = true } }
                                        } else {
                                            navController.navigate("painel_estabelecimento") { popUpTo("inicio") { inclusive = true } }
                                        }
                                    },
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                            composable("perfil") {
                                TelaPerfil(
                                    uid = userId,
                                    isLogado = isLogado,
                                    viewModel = perfilViewModel,
                                    onLoginClick = { navController.navigate("selecao_perfil") },
                                    onIrParaAgendamentos = { telaAtualBarra = "agendamentos"; navController.navigate("agendamentos") },
                                    onIrParaFavoritos = { telaAtualBarra = "favoritos"; navController.navigate("favoritos") },
                                    onIrParaPainelParceiro = {
                                        if (tipoPerfilAtual == "estabelecimento") {
                                            navController.navigate("painel_estabelecimento")
                                        } else {
                                            Toast.makeText(context, "Acesso permitido apenas para contas de estabelecimentos parceiros.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onSair = {
                                        explorarViewModel.limparFavoritos()
                                        authViewModel.signOut()
                                        tipoPerfilState = "cliente"
                                        telaAtualBarra = "inicio"
                                        navController.navigate("inicio") { popUpTo(0) }
                                    }
                                )
                            }
                            composable("detalhes") {
                                TelaDetalhesEstabelecimento(
                                    estabelecimento = estabelecimentoSelecionado,
                                    agendamentoViewModel = agendamentoViewModel,
                                    explorarViewModel = explorarViewModel,
                                    uid = userId,
                                    onVoltar = { navController.popBackStack() },
                                    onAvancarAgendamento = {
                                        if (!isLogado) {
                                            mostrarDialogLoginRequerido = true
                                        } else {
                                            navController.navigate("agendamento_fluxo")
                                        }
                                    }
                                )
                            }
                            composable("agendamento_fluxo") {
                                TelaAgendamentoFluxo(
                                    estabelecimento = estabelecimentoSelecionado,
                                    clienteId = userId,
                                    clienteNome = currentUser?.displayName ?: perfilViewModel.perfil?.nomeCompleto ?: "Cliente",
                                    clienteTelefone = perfilViewModel.perfil?.telefone?.ifBlank { "(11) 99999-9999" } ?: "(11) 99999-9999",
                                    viewModel = agendamentoViewModel,
                                    onVoltar = { navController.popBackStack() },
                                    onSucesso = {
                                        Toast.makeText(context, "Agendamento realizado com sucesso!", Toast.LENGTH_LONG).show()
                                        telaAtualBarra = "agendamentos"
                                        navController.navigate("agendamentos") { popUpTo("inicio") }
                                    }
                                )
                            }
                            composable("painel_estabelecimento") {
                                // Proteção de acesso: se não for parceiro, impede exibição do painel administrativo
                                if (tipoPerfilAtual != "estabelecimento") {
                                    LaunchedEffect(Unit) {
                                        Toast.makeText(context, "Acesso restrito a estabelecimentos parceiros.", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    }
                                } else {
                                    TelaPainelEstabelecimento(
                                        estabelecimentoId = "1",
                                        viewModel = estabelecimentoViewModel,
                                        onIrParaGerenciarServicos = { navController.navigate("gerenciar_servicos") },
                                        onIrParaConfigurarAgenda = { navController.navigate("configuracao_agenda") },
                                        onVoltar = { navController.popBackStack() }
                                    )
                                }
                            }
                            composable("gerenciar_servicos") {
                                TelaGerenciarServicos(
                                    estabelecimentoId = "1",
                                    viewModel = estabelecimentoViewModel,
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                            composable("configuracao_agenda") {
                                TelaConfiguracaoAgenda(
                                    viewModel = estabelecimentoViewModel,
                                    onVoltar = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun verificarPermissaoEObterGPS() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gpsPermitido = true
            obterLocalizacaoGPS()
        } else {
            solicitarPermissoes()
        }
    }

    private fun solicitarPermissoes() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.WRITE_CALENDAR
            )
        )
    }

    private fun obterLocalizacaoGPS() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        try {
                            val geocoder = Geocoder(this@MainActivity, Locale.getDefault())
                            val addresses: List<Address>? = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                            val textoLocal = if (!addresses.isNullOrEmpty()) {
                                val bairro = addresses[0].subLocality ?: addresses[0].thoroughfare ?: "Local atual"
                                val cidade = addresses[0].adminArea ?: ""
                                "$bairro, $cidade"
                            } else {
                                "São Paulo, SP"
                            }
                            withContext(Dispatchers.Main) {
                                localizacaoAtual = textoLocal
                            }
                        } catch (_: Exception) {
                            withContext(Dispatchers.Main) {
                                localizacaoAtual = "São Paulo, SP"
                            }
                        }
                    }
                } else {
                    localizacaoAtual = "São Paulo, SP"
                }
            }
        } catch (_: SecurityException) {
            localizacaoAtual = "São Paulo, SP"
        }
    }
}
