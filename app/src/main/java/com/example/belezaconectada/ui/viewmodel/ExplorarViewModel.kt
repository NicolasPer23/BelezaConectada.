package com.example.belezaconectada.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.belezaconectada.data.model.Estabelecimento
import com.example.belezaconectada.data.repository.FavoritosRepository

class ExplorarViewModel(
    private val favoritosRepository: FavoritosRepository = FavoritosRepository()
) : ViewModel() {

    var textoBusca by mutableStateOf("")
        private set

    var filtroPreco by mutableStateOf("")
        private set

    var filtroDistancia by mutableStateOf("")
        private set

    var categoriaSelecionada by mutableStateOf("")
        private set

    // Conjunto reativo dos IDs dos estabelecimentos favoritados
    val favoritosIds = mutableStateListOf<String>()

    val listaEstabelecimentos = listOf(
        Estabelecimento(
            id = "1",
            nome = "Studio Aura",
            subcategoria = "Salão de beleza",
            categoria = "Cabelos",
            descricao = "Especialistas em cortes femininos, coloração, mechas e tratamentos reconstrutivos.",
            tag = "Populares",
            avaliacao = "4.9",
            avaliacoesCount = "128",
            distancia = "1.2 km",
            status = "Aberto",
            preco = "$$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=500",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=500",
                "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=500",
                "https://images.unsplash.com/photo-1562322140-8baeececf3df?w=500"
            )
        ),
        Estabelecimento(
            id = "2",
            nome = "Esmalteria Bella",
            subcategoria = "Manicure e Pedicure",
            categoria = "Unhas",
            descricao = "Alongamento em fibra de vidro, unhas em gel e cutilagem russa impecável.",
            tag = "Promoção",
            avaliacao = "4.8",
            avaliacoesCount = "95",
            distancia = "0.8 km",
            status = "Aberto",
            preco = "$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1604654894610-df63bc536371?w=500",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1604654894610-df63bc536371?w=500",
                "https://images.unsplash.com/photo-1632345031435-8727f6897d53?w=500"
            )
        ),
        Estabelecimento(
            id = "3",
            nome = "Barbearia Viking",
            subcategoria = "Barbearia Tradicional",
            categoria = "Barbearia",
            descricao = "Cortes masculinos degradê, barba com toalha quente e tratamento para fios.",
            tag = "Destaque",
            avaliacao = "4.7",
            avaliacoesCount = "210",
            distancia = "2.5 km",
            status = "Aberto",
            preco = "$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=500",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=500",
                "https://images.unsplash.com/photo-1621605815971-fbc98d665033?w=500"
            )
        ),
        Estabelecimento(
            id = "4",
            nome = "Clínica Glow",
            subcategoria = "Estética Facial",
            categoria = "Estética & Massagem",
            descricao = "Limpeza de pele profunda, drenagem linfática, botox e rejuvenescimento.",
            tag = "Novo",
            avaliacao = "5.0",
            avaliacoesCount = "42",
            distancia = "3.1 km",
            status = "Aberto",
            preco = "$$$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?w=500",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?w=500",
                "https://images.unsplash.com/photo-1512290900673-7002008e33f3?w=500"
            )
        )
    )

    fun carregarFavoritos(uid: String) {
        favoritosRepository.getFavoritosIds(uid) { ids ->
            favoritosIds.clear()
            favoritosIds.addAll(ids)
        }
    }

    fun alternarFavorito(uid: String, estabelecimentoId: String) {
        favoritosRepository.alternarFavorito(uid, estabelecimentoId) { isFav ->
            if (isFav) {
                if (!favoritosIds.contains(estabelecimentoId)) favoritosIds.add(estabelecimentoId)
            } else {
                favoritosIds.remove(estabelecimentoId)
            }
        }
    }

    fun isFavorito(estabelecimentoId: String): Boolean {
        return favoritosIds.contains(estabelecimentoId)
    }

    fun updateTextoBusca(novoTexto: String) {
        textoBusca = novoTexto
    }

    fun updateFiltroPreco(novoPreco: String) {
        filtroPreco = novoPreco
    }

    fun updateFiltroDistancia(novaDistancia: String) {
        filtroDistancia = novaDistancia
    }

    fun updateCategoriaSelecionada(novaCategoria: String) {
        categoriaSelecionada = novaCategoria
    }

    fun limparFiltros() {
        filtroPreco = ""
        filtroDistancia = ""
        categoriaSelecionada = ""
    }

    fun obterEstabelecimentosFiltrados(): List<Estabelecimento> {
        return listaEstabelecimentos.map { est ->
            est.copy(favorito = favoritosIds.contains(est.id))
        }.filter { est ->
            val bateCategoria = categoriaSelecionada.isEmpty() || est.categoria.contains(categoriaSelecionada, ignoreCase = true) || categoriaSelecionada.contains(est.categoria, ignoreCase = true)
            val bateTexto = textoBusca.isEmpty() || est.nome.contains(textoBusca, ignoreCase = true) || est.subcategoria.contains(textoBusca, ignoreCase = true)
            val batePreco = filtroPreco.isEmpty() || est.preco == filtroPreco
            val distNum = est.distancia.replace(" km", "").toDoubleOrNull() ?: 0.0
            val distMax = filtroDistancia.toDoubleOrNull() ?: 999.0
            val bateDistancia = filtroDistancia.isEmpty() || distNum <= distMax

            bateCategoria && bateTexto && batePreco && bateDistancia
        }
    }

    fun obterFavoritados(): List<Estabelecimento> {
        return listaEstabelecimentos.filter { favoritosIds.contains(it.id) }.map {
            it.copy(favorito = true)
        }
    }
}
