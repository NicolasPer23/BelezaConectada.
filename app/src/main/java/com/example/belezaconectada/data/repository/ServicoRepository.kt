package com.example.belezaconectada.data.repository

import com.example.belezaconectada.data.model.Servico
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ServicoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private val servicosDemonstrativos = mutableListOf(
            // Studio Aura (id = 1)
            Servico("s1", "1", "Corte Feminino com Escova", "Corte personalizado, lavagem especial e finalização com escova.", "Cabelos", 120.0, 60, "p1", "Ana Silva", "", true),
            Servico("s2", "1", "Coloração e Mechas", "Coloração completa com produtos de alta hidratação.", "Cabelos", 250.0, 120, "p1", "Ana Silva", "", true),
            Servico("s3", "1", "Tratamento de Reconstrução", "Recuperação profunda para fios danificados.", "Cabelos", 150.0, 45, "p2", "Carla Dias", "", true),
            Servico("s4", "1", "Penteado para Eventos", "Penteados modernos para festas e casamentos.", "Cabelos", 180.0, 60, "p2", "Carla Dias", "", true),

            // Esmalteria Bella (id = 2)
            Servico("s5", "2", "Manicure e Pedicure Simples", "Cutilagem, esmaltação e hidratação das mãos e pés.", "Unhas", 60.0, 45, "p3", "Beatriz Lima", "", true),
            Servico("s6", "2", "Alongamento em Gel", "Aplicação de fibra/gel com acabamento natural.", "Unhas", 140.0, 90, "p3", "Beatriz Lima", "", true),

            // Barbearia Viking (id = 3)
            Servico("s7", "3", "Corte Masculino Degradê", "Corte moderno na tesoura e máquina com lavagem.", "Barbearia", 50.0, 30, "p4", "Carlos Barbeiro", "", true),
            Servico("s8", "3", "Barba Completa com Toalha Quente", "Modelagem da barba com hidratação e toalha aquecida.", "Barbearia", 45.0, 30, "p4", "Carlos Barbeiro", "", true),

            // Clínica Glow (id = 4)
            Servico("s9", "4", "Limpeza de Pele Profunda", "Remoção de impurezas, extração e máscara LED.", "Estética & Massagem", 180.0, 60, "p5", "Dra. Juliana", "", true),
            Servico("s10", "4", "Massagem Modeladora", "Massagem localizada para redução de medidas e drenagem.", "Estética & Massagem", 130.0, 50, "p5", "Dra. Juliana", "", true)
        )
        private val idsExcluidos = mutableSetOf<String>()
    }

    fun getServicosDoEstabelecimento(
        estabelecimentoId: String,
        onResult: (List<Servico>) -> Unit
    ) {
        if (estabelecimentoId.isBlank()) {
            onResult(emptyList())
            return
        }
        db.collection("servicos")
            .whereEqualTo("estabelecimentoId", estabelecimentoId)
            .get()
            .addOnSuccessListener { snapshot ->
                val listaServicosDb = snapshot.toObjects(Servico::class.java)
                val listaDemo = servicosDemonstrativos.filter {
                    it.estabelecimentoId == estabelecimentoId && !idsExcluidos.contains(it.id)
                }
                // Prioriza dados salvos no Firestore sobre os valores padrão
                val todos = (listaServicosDb + listaDemo).distinctBy { it.id }
                onResult(todos)
            }
            .addOnFailureListener {
                val listaDemo = servicosDemonstrativos.filter {
                    it.estabelecimentoId == estabelecimentoId && !idsExcluidos.contains(it.id)
                }
                onResult(listaDemo)
            }
    }

    fun adicionarServico(
        servico: Servico,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        val servicoComId = if (servico.id.isBlank()) {
            servico.copy(id = db.collection("servicos").document().id)
        } else {
            servico
        }
        idsExcluidos.remove(servicoComId.id)
        servicosDemonstrativos.removeAll { it.id == servicoComId.id }
        servicosDemonstrativos.add(servicoComId)

        db.collection("servicos").document(servicoComId.id)
            .set(servicoComId, SetOptions.merge())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, "Erro ao salvar serviço: ${e.localizedMessage}")
            }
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
            .set(servico, SetOptions.merge())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, "Erro ao atualizar serviço: ${e.localizedMessage}")
            }
    }

    fun excluirServico(
        servicoId: String,
        onResult: (sucesso: Boolean, mensagemErro: String?) -> Unit
    ) {
        idsExcluidos.add(servicoId)
        servicosDemonstrativos.removeAll { it.id == servicoId }

        db.collection("servicos").document(servicoId)
            .delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e ->
                onResult(false, "Erro ao excluir serviço: ${e.localizedMessage}")
            }
    }
}
