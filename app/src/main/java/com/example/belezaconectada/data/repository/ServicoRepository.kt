package com.example.belezaconectada.data.repository

import com.example.belezaconectada.data.model.Servico
import com.google.firebase.firestore.FirebaseFirestore

class ServicoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // Serviços demonstrativos pré-carregados para testes
    private val servicosDemonstrativos = listOf(
        // Studio Aura (id = 1)
        Servico("s1", "1", "Corte Feminino com Escova", "Corte personalizado, lavagem especial e finalização com escova.", "Cabelo", 120.0, 60, "p1", "Ana Silva", true),
        Servico("s2", "1", "Coloração e Mechas", "Coloração completa com produtos de alta hidratação.", "Cabelo", 250.0, 120, "p1", "Ana Silva", true),
        Servico("s3", "1", "Tratamento de Reconstrução", "Recuperação profunda para fios danificados.", "Cabelo", 150.0, 45, "p2", "Carla Dias", true),
        Servico("s4", "1", "Penteado para Eventos", "Penteados modernos para festas e casamentos.", "Cabelo", 180.0, 60, "p2", "Carla Dias", true),

        // Esmalteria Bella (id = 2)
        Servico("s5", "2", "Manicure e Pedicure Simples", "Cutilagem, esmaltação e hidratação das mãos e pés.", "Unhas", 60.0, 45, "p3", "Beatriz Lima", true),
        Servico("s6", "2", "Alongamento em Gel", "Aplicação de fibra/gel com acabamento natural.", "Unhas", 140.0, 90, "p3", "Beatriz Lima", true),

        // Barbearia Viking (id = 3)
        Servico("s7", "3", "Corte Masculino Degradê", "Corte moderno na tesoura e máquina com lavagem.", "Barba", 50.0, 30, "p4", "Carlos Barbeiro", true),
        Servico("s8", "3", "Barba Completa com Toalha Quente", "Modelagem da barba com hidratação e toalha aquecida.", "Barba", 45.0, 30, "p4", "Carlos Barbeiro", true),

        // Clínica Glow (id = 4)
        Servico("s9", "4", "Limpeza de Pele Profunda", "Remoção de impurezas, extração e máscara LED.", "Estética", 180.0, 60, "p5", "Dra. Juliana", true),
        Servico("s10", "4", "Massagem Modeladora", "Massagem localizada para redução de medidas e drenagem.", "Estética", 130.0, 50, "p5", "Dra. Juliana", true)
    ).toMutableList()

    fun getServicosDoEstabelecimento(
        estabelecimentoId: String,
        onResult: (List<Servico>) -> Unit
    ) {
        db.collection("servicos")
            .whereEqualTo("estabelecimentoId", estabelecimentoId)
            .get()
            .addOnSuccessListener { snapshot ->
                val listaServicosDb = snapshot.toObjects(Servico::class.java)
                val listaDemo = servicosDemonstrativos.filter { it.estabelecimentoId == estabelecimentoId }
                // Combina serviços do banco Firestore com os demonstrativos de exemplo
                val todos = (listaDemo + listaServicosDb).distinctBy { it.id }
                onResult(todos)
            }
            .addOnFailureListener {
                val listaDemo = servicosDemonstrativos.filter { it.estabelecimentoId == estabelecimentoId }
                onResult(listaDemo)
            }
    }

    fun adicionarServico(
        servico: Servico,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        val servicoComId = if (servico.id.isBlank()) servico.copy(id = db.collection("servicos").document().id) else servico
        servicosDemonstrativos.add(servicoComId)

        db.collection("servicos").document(servicoComId.id)
            .set(servicoComId)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(true, "Salvo localmente. Erro no servidor: ${e.localizedMessage}") }
    }

    fun atualizarServico(
        servico: Servico,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        val index = servicosDemonstrativos.indexOfFirst { it.id == servico.id }
        if (index != -1) {
            servicosDemonstrativos[index] = servico
        }

        db.collection("servicos").document(servico.id)
            .set(servico)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(true, "Atualizado localmente: ${e.localizedMessage}") }
    }

    fun excluirServico(
        servicoId: String,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        servicosDemonstrativos.removeAll { it.id == servicoId }

        db.collection("servicos").document(servicoId)
            .delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(true, "Removido localmente: ${e.localizedMessage}") }
    }
}
