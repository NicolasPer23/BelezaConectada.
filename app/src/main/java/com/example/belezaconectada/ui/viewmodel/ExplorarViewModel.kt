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
            nome = "Studio Aura Hair & Beauty",
            subcategoria = "Salão de Beleza",
            categoria = "Cabelos",
            descricao = "Ambiente sofisticado especializado em mechas, balayage, cortes estilizados e reconstrução capilar avançada.",
            tag = "Destaque",
            avaliacao = "4.9",
            avaliacoesCount = "142",
            distancia = "1.2 km",
            status = "Aberto",
            preco = "$$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=800",
            logoUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=200",
            enderecoCompleto = "Av. Paulista, 1500 - Jardins, São Paulo - SP",
            telefoneComercial = "(11) 3214-5500",
            whatsappComercial = "(11) 98888-5500",
            instagram = "@studioaurabeauty",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=800",
                "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?w=800",
                "https://images.unsplash.com/photo-1562322140-8baeececf3df?w=800",
                "https://images.unsplash.com/photo-1580618672591-eb180b1a973f?w=800"
            )
        ),
        Estabelecimento(
            id = "2",
            nome = "Esmalteria Bella Unhas",
            subcategoria = "Manicure e Pedicure",
            categoria = "Unhas",
            descricao = "Especialistas em alongamento em fibra de vidro, unhas em gel, nail art exclusiva e cutilagem russa.",
            tag = "Promoção",
            avaliacao = "4.8",
            avaliacoesCount = "98",
            distancia = "0.8 km",
            status = "Aberto",
            preco = "$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1604654894610-df63bc536371?w=800",
            logoUrl = "https://images.unsplash.com/photo-1632345031435-8727f6897d53?w=200",
            enderecoCompleto = "Rua Augusta, 890 - Consolação, São Paulo - SP",
            telefoneComercial = "(11) 3105-8844",
            whatsappComercial = "(11) 97777-8844",
            instagram = "@bellaunhas.esmalteria",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1604654894610-df63bc536371?w=800",
                "https://images.unsplash.com/photo-1632345031435-8727f6897d53?w=800",
                "https://images.unsplash.com/photo-1519014816548-bf5fe059798b?w=800"
            )
        ),
        Estabelecimento(
            id = "3",
            nome = "Barbearia Viking Club",
            subcategoria = "Barbearia Tradicional",
            categoria = "Barbearia",
            descricao = "Atendimento premium masculino com cortes estilo degradê, barba na toalha quente e espaço pub exclusivo.",
            tag = "Popular",
            avaliacao = "4.9",
            avaliacoesCount = "215",
            distancia = "2.5 km",
            status = "Aberto",
            preco = "$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=800",
            logoUrl = "https://images.unsplash.com/photo-1621605815971-fbc98d665033?w=200",
            enderecoCompleto = "Rua Oscar Freire, 420 - Pinheiros, São Paulo - SP",
            telefoneComercial = "(11) 3088-1200",
            whatsappComercial = "(11) 96666-1200",
            instagram = "@vikingclub.barber",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=800",
                "https://images.unsplash.com/photo-1621605815971-fbc98d665033?w=800",
                "https://images.unsplash.com/photo-1585747860715-2ba37e788b70?w=800"
            )
        ),
        Estabelecimento(
            id = "4",
            nome = "Clínica Glow Estética Facial",
            subcategoria = "Estética e Dermatologia",
            categoria = "Estética & Massagem",
            descricao = "Procedimentos estéticos avançados como harmonização, Botox, limpeza de pele profunda e peeling de diamante.",
            tag = "Novo",
            avaliacao = "5.0",
            avaliacoesCount = "45",
            distancia = "3.1 km",
            status = "Aberto",
            preco = "$$$$",
            favorito = false,
            imagemUrl = "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?w=800",
            logoUrl = "https://images.unsplash.com/photo-1512290900673-7002008e33f3?w=200",
            enderecoCompleto = "Alameda Santos, 1200 - Paraíso, São Paulo - SP",
            telefoneComercial = "(11) 3251-9000",
            whatsappComercial = "(11) 95555-9000",
            instagram = "@glowestetica.sp",
            portfolioImagens = listOf(
                "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?w=800",
                "https://images.unsplash.com/photo-1512290900673-7002008e33f3?w=800",
                "https://images.unsplash.com/photo-1540555700478-4be289fbecef?w=800"
            )
        )
    )

    fun carregarFavoritos(uid: String) {
        if (uid.isBlank()) {
            limparFavoritos()
            return
        }
        favoritosRepository.getFavoritosIds(uid) { ids ->
            favoritosIds.clear()
            favoritosIds.addAll(ids)
        }
    }

    fun limparFavoritos() {
        favoritosIds.clear()
        favoritosRepository.limparFavoritos()
    }

    fun alternarFavorito(uid: String, estabelecimentoId: String) {
        if (uid.isBlank()) return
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
