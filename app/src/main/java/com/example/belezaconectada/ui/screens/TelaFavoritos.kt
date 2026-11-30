package com.example.belezaconectada.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.ui.viewmodel.ExplorarViewModel

@Composable
fun TelaFavoritos(
    uid: String = "",
    isLogado: Boolean,
    explorarViewModel: ExplorarViewModel? = null,
    onEstabelecimentoClick: (Estabelecimento) -> Unit = {},
    onExplorar: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            explorarViewModel?.carregarFavoritos(uid)
        }
    }

    val favoritados = explorarViewModel?.obterFavoritados() ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9FA))
            .padding(20.dp)
    ) {
        Text(text = "Meus Favoritos ❤️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
        Spacer(modifier = Modifier.height(16.dp))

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
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Acesse seus Favoritos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Você precisa estar conectado para visualizar e salvar seus estabelecimentos favoritos.",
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
        } else if (favoritados.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFFFFF0F5), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.FavoriteBorder, contentDescription = null, tint = Color(0xFF8E4772), modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Você ainda não tem favoritos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Explore os estabelecimentos e adicione seus preferidos tocando no coração!",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onExplorar,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E4772)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Explorar Salões Agora", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favoritados) { est ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEstabelecimentoClick(est) }
                    ) {
                        Column {
                            Box {
                                if (est.imagemUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = est.imagemUrl,
                                        contentDescription = est.nome,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { explorarViewModel?.alternarFavorito(uid, est.id) },
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Favorito",
                                        tint = Color.Red,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = est.nome, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D2D2D))
                                    Text(text = est.preco, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E4772))
                                }
                                Text(text = "${est.subcategoria} • ${est.distancia}", fontSize = 12.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "${est.avaliacao} (${est.avaliacoesCount})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
