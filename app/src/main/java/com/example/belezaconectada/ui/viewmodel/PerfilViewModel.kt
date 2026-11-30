package com.example.belezaconectada.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.belezaconectada.data.model.PerfilUsuario
import com.example.belezaconectada.data.repository.PerfilRepository

class PerfilViewModel(
    private val perfilRepository: PerfilRepository = PerfilRepository()
) : ViewModel() {

    var perfil by mutableStateOf<PerfilUsuario?>(null)
        private set

    var carregando by mutableStateOf(false)
    var mensagemSucesso by mutableStateOf("")
    var mensagemErro by mutableStateOf("")

    fun carregarPerfil(uid: String) {
        if (uid.isBlank()) return
        carregando = true
        perfilRepository.getPerfil(uid) { perfilObtido ->
            carregando = false
            perfil = perfilObtido
        }
    }

    fun salvarPerfil(perfilAtualizado: PerfilUsuario) {
        carregando = true
        mensagemErro = ""
        mensagemSucesso = ""
        perfilRepository.salvarPerfil(perfilAtualizado) { sucesso, erro ->
            carregando = false
            if (sucesso) {
                perfil = perfilAtualizado
                mensagemSucesso = "Perfil atualizado com sucesso!"
            } else {
                mensagemErro = erro ?: "Erro ao salvar alterações no perfil."
            }
        }
    }
}
