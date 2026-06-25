package com.example.financeflow.model

data class Transacoes(
    val numero: Int = 0,
    val valor: String = "",
    val descricao: String = "",
    val data: String = "",
    val tipo: String = "",
    val hora: String = "",
    val categoria: String = ""
)