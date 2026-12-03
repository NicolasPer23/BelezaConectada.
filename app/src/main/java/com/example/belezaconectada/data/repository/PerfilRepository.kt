package com.example.belezaconectada.data.repository

import com.example.belezaconectada.data.model.PerfilUsuario
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class PerfilRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getPerfil(
        uid: String,
        onResult: (PerfilUsuario?) -> Unit
    ) {
        if (uid.isBlank()) {
            onResult(null)
            return
        }
        db.collection("usuarios").document(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val perfil = snapshot.toObject(PerfilUsuario::class.java)
                onResult(perfil)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    fun salvarPerfil(
        perfil: PerfilUsuario,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        if (perfil.uid.isBlank()) {
            onResult(false, "Usuário inválido.")
            return
        }
        db.collection("usuarios").document(perfil.uid)
            .set(perfil, SetOptions.merge())
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, "Erro ao salvar perfil: ${e.localizedMessage}")
            }
    }

    fun atualizarNotificacoes(
        uid: String,
        ativo: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        if (uid.isBlank()) {
            onResult(false)
            return
        }
        db.collection("usuarios").document(uid)
            .set(mapOf("notificacoesAtivas" to ativo), SetOptions.merge())
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
