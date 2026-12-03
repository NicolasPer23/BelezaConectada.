package com.example.belezaconectada.data.repository

import com.google.firebase.firestore.FirebaseFirestore

class FavoritosRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // Memória local de segurança para favoritos quando offline
    private val favoritosMemoria = mutableSetOf<String>()

    fun getFavoritosIds(
        uid: String,
        onResult: (List<String>) -> Unit
    ) {
        if (uid.isBlank()) {
            favoritosMemoria.clear()
            onResult(emptyList())
            return
        }

        db.collection("usuarios").document(uid).collection("favoritos")
            .get()
            .addOnSuccessListener { snapshot ->
                val ids = snapshot.documents.map { it.id }
                favoritosMemoria.clear()
                favoritosMemoria.addAll(ids)
                onResult(ids)
            }
            .addOnFailureListener {
                onResult(favoritosMemoria.toList())
            }
    }

    fun limparFavoritos() {
        favoritosMemoria.clear()
    }

    fun alternarFavorito(
        uid: String,
        estabelecimentoId: String,
        onResult: (isFavorito: Boolean) -> Unit
    ) {
        if (uid.isBlank()) {
            onResult(false)
            return
        }

        val jaFavorito = favoritosMemoria.contains(estabelecimentoId)

        if (jaFavorito) {
            favoritosMemoria.remove(estabelecimentoId)
            db.collection("usuarios").document(uid).collection("favoritos")
                .document(estabelecimentoId)
                .delete()
            onResult(false)
        } else {
            favoritosMemoria.add(estabelecimentoId)
            val dados = hashMapOf(
                "estabelecimentoId" to estabelecimentoId,
                "adicionadoEm" to System.currentTimeMillis()
            )
            db.collection("usuarios").document(uid).collection("favoritos")
                .document(estabelecimentoId)
                .set(dados)
            onResult(true)
        }
    }
}
