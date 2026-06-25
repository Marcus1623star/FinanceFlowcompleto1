package com.example.financeflow.Repositorio

import com.example.financeflow.model.Transacoes
import com.google.firebase.database.FirebaseDatabase

class TransacaoRepositorio {
    private val database = FirebaseDatabase.getInstance().getReference("transacoes")

    fun salvarTransacao(transacao: Transacoes, callback: (Boolean, String) -> Unit) {
        database.push().setValue(transacao)
            .addOnSuccessListener { callback(true, "Transação Salva com Sucesso!") }
            .addOnFailureListener { callback(false, "Erro ao salvar a transação: ${it.message}") }
    }

}