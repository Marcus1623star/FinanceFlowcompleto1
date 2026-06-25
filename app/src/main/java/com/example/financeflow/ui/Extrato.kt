package com.example.financeflow.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.financeflow.R
import com.example.financeflow.adapter.TransacoesAdapter
import com.example.financeflow.model.Transacoes
import com.example.financeflow.ui.graficoactivity.GraficoActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ExtratoActivity : AppCompatActivity() {

    private lateinit var recyclerTransacoes: RecyclerView
    private lateinit var transacaoAdapter: TransacoesAdapter
    private lateinit var transacoesList: MutableList<Transacoes>
    private var transacoesRef: DatabaseReference? = null
    private var listener: ValueEventListener? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_extrato)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        transacoesRef = FirebaseDatabase.getInstance().getReference("transacoes")

        configurarInterface()
        buscarDadosDoFirebase()
    }

    private fun configurarInterface() {
        // Inicialização dos componentes
        recyclerTransacoes = findViewById(R.id.rvtransacoes)
        val btVoltar = findViewById<Button>(R.id.btvoltar)
        val btGrafico = findViewById<Button>(R.id.btgrafico)

        // Configuração do RecyclerView
        recyclerTransacoes.layoutManager = LinearLayoutManager(this)
        transacoesList = mutableListOf()
        transacaoAdapter = TransacoesAdapter(transacoesList)
        recyclerTransacoes.adapter = transacaoAdapter

        // Cliques dos botões
        btVoltar.setOnClickListener { finish() }

        btGrafico.setOnClickListener {
            val intent = Intent(this, GraficoActivity::class.java)
            startActivity(intent)
        }
    }

    private fun buscarDadosDoFirebase() {
        val database = FirebaseDatabase.getInstance()
        val transacoesRef = database.getReference("transacoes")
        val tvSaldoTotal = findViewById<TextView>(R.id.tvSaldoTotal)

        listener = object : ValueEventListener {
            @SuppressLint("NotifyDataSetChanged")
            override fun onDataChange(snapshot: DataSnapshot) {
                transacoesList.clear()
                var saldoTotal = 0.0

                for (item in snapshot.children) {
                    val t = item.getValue(Transacoes::class.java)
                    t?.let {
                        transacoesList.add(it)

                        // Lógica de cálculo de saldo
                        val valorNumerico = it.valor.replace("R$", "")
                            .replace(",", ".")
                            .trim()
                            .toDoubleOrNull() ?: 0.0

                        if (it.tipo == "Crédito") {
                            saldoTotal += valorNumerico
                        } else {
                            saldoTotal -= valorNumerico
                        }
                    }
                }

                // Atualização da UI app's o processamento dos dados
                atualizarSaldoUI(tvSaldoTotal, saldoTotal)
                transacoesList.reverse()
                transacaoAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ExtratoActivity,
                    "Erro ao buscar dados: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        transacoesRef.addValueEventListener(listener!!)
    }

    private fun atualizarSaldoUI(textView: TextView, saldo: Double) {
        textView.text = getString(R.string.formato_saldo, saldo)
        textView.setTextColor(if (saldo < 0) Color.RED else Color.BLUE)
    }
    override fun onDestroy() {
        super.onDestroy()
        listener?.let { transacoesRef?.removeEventListener(it) }
    }
}