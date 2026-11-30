package com.example.belezaconectada.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // Estado reativo do usuário autenticado observado em tempo real
    var currentUser by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    init {
        try {
            val settings = firestoreSettings {
                setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            }
            db.firestoreSettings = settings
        } catch (_: Exception) {
            // Configuração já aplicada
        }

        // Monitoramento contínuo de sessão (AuthStateListener)
        auth.addAuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
    }

    fun isUserLoggedIn(): Boolean = currentUser != null

    fun isEmailVerified(): Boolean = currentUser?.isEmailVerified == true

    fun signOut() {
        auth.signOut()
        currentUser = null
    }

    /**
     * Autentica o usuário existente com e-mail e senha.
     *
     * Se o usuário já possuir uma conta no Firebase Auth, a sessão é reconhecida imediatamente.
     * Caso o documento do usuário ainda não exista no Firestore, ele é criado/recuperado
     * automaticamente sem solicitar um novo cadastro.
     */
    fun signInWithEmail(
        email: String,
        senha: String,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        currentUser = user
                        val userId = user.uid

                        // Verifica e recupera/cria o documento de perfil no Firestore se necessário
                        db.collection("usuarios").document(userId).get()
                            .addOnSuccessListener { doc ->
                                if (!doc.exists()) {
                                    val nomeExtraido = user.displayName.takeIf { !it.isNullOrBlank() }
                                        ?: email.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                                    val dadosIniciais = hashMapOf(
                                        "uid" to userId,
                                        "nome" to nomeExtraido,
                                        "email" to email,
                                        "tipoPerfil" to "cliente",
                                        "criadoEm" to System.currentTimeMillis()
                                    )
                                    db.collection("usuarios").document(userId).set(dadosIniciais)
                                }
                                onResult(true, null)
                            }
                            .addOnFailureListener {
                                // Se falhar a leitura do Firestore, o login no Auth foi concluído com sucesso
                                onResult(true, null)
                            }
                    } else {
                        onResult(false, "Erro ao recuperar dados do usuário logado.")
                    }
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Credenciais inválidas. Verifique seu e-mail e senha.")
                }
            }
    }

    fun redefinirSenha(
        email: String,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Erro ao enviar e-mail de redefinição de senha.")
                }
            }
    }

    fun cadastrarUsuario(
        email: String,
        senha: String,
        nome: String,
        sobrenome: String = "",
        telefone: String = "",
        dataNascimento: String = "",
        genero: String = "",
        isEstabelecimento: Boolean,
        cnpj: String,
        aceitouTermos: Boolean = true,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    currentUser = user
                    val userId = user?.uid ?: ""

                    val dadosUsuario = hashMapOf(
                        "uid" to userId,
                        "nome" to nome,
                        "sobrenome" to sobrenome,
                        "nomeCompleto" to "$nome $sobrenome".trim(),
                        "telefone" to telefone,
                        "dataNascimento" to dataNascimento,
                        "genero" to genero,
                        "email" to email,
                        "tipoPerfil" to if (isEstabelecimento) "estabelecimento" else "cliente",
                        "cnpj" to if (isEstabelecimento) cnpj else "",
                        "aceitouTermos" to aceitouTermos,
                        "statusAprovacao" to if (isEstabelecimento) "PENDENTE" else "APROVADO",
                        "criadoEm" to System.currentTimeMillis()
                    )

                    db.collection("usuarios").document(userId)
                        .set(dadosUsuario)
                        .addOnSuccessListener {
                            user?.sendEmailVerification()
                            onResult(true, null)
                        }
                        .addOnFailureListener { e ->
                            onResult(false, "Erro ao guardar dados no banco: ${e.localizedMessage}")
                        }
                } else {
                    onResult(false, task.exception?.localizedMessage ?: "Erro ao criar conta.")
                }
            }
    }

    fun checarVerificacaoEmail(
        onResult: (verificado: Boolean, mensagemErro: String?) -> Unit
    ) {
        auth.currentUser?.reload()?.addOnCompleteListener {
            val user = auth.currentUser
            currentUser = user
            if (user?.isEmailVerified == true) {
                onResult(true, null)
            } else {
                onResult(false, "E-mail ainda não verificado. Por favor, cheque sua caixa de entrada.")
            }
        } ?: onResult(false, "Nenhum usuário conectado.")
    }
}
