package com.example.financeflow.ui

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.financeflow.R
import com.example.financeflow.Repositorio.TransacaoRepositorio
import com.example.financeflow.model.Transacoes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val repositorio = TransacaoRepositorio()

    @SuppressLint("DefaultLocale")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btlistar = findViewById<Button>(R.id.btlistar)
        val etvalor = findViewById<EditText>(R.id.etvalor)
        val etdescricao = findViewById<EditText>(R.id.etdescricao)
        val etdata = findViewById<EditText>(R.id.etdata)
        val rgtipo = findViewById<RadioGroup>(R.id.rgtipo)
        val btsalvar = findViewById<Button>(R.id.btsalvar)
        val btSair = findViewById<Button>(R.id.btSair)
        val spCategoria = findViewById<Spinner>(R.id.spCategoria)
        val categorias = arrayOf(
            "Salário",
            "Alimentação",
            "Educação",
            "C. de Crédito",
            "Investimentos",
            "Transporte",
            "Lazer",
            "Saúde",
            "Moradia",
            "Ganhos Extras",
            "Outros"
        )
        val adapterSpinner =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)
        spCategoria.adapter = adapterSpinner

        etdata.setOnClickListener {
            val c = Calendar.getInstance()
            val ano = c.get(Calendar.YEAR)
            val mes = c.get(Calendar.MONTH)
            val dia = c.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, year, month, day ->

                val dataformatada = String.format("%02d/%02d/%04d", day, month + 1, year)
                etdata.setText(dataformatada)
            }, ano, mes, dia)
            dpd.show()
        }

        btsalvar.setOnClickListener {
            val numero = (1..9999).random()
            val valor = etvalor.text.toString().replace(",", ".")
            val valorNumerico = valor.toDoubleOrNull() ?: 0.0
            if (valorNumerico <= 0) {
                Toast.makeText(this, "Valor Inválido", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val descricao = etdescricao.text.toString()
            val dataselecionada = etdata.text.toString()
            val tipodetransacao = rgtipo.checkedRadioButtonId


            val tipoString =
                if (tipodetransacao == R.id.rbcredito) {
                    "Crédito"
                } else {
                    "Débito"
                }

            if (valor.isNotEmpty() && descricao.isNotEmpty() && dataselecionada.isNotEmpty() && tipodetransacao != -1) {

                //pegar data e hora atual
                val horaatual = Date()
                val horaformatada =
                    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(horaatual)
                val categoriaSelecionada =
                    spCategoria.selectedItem.toString()
                val transacaoParaSalvar = Transacoes(
                    numero = numero,
                    valor = String.format("%.2f", valorNumerico).replace(".", ","),
                    descricao = descricao,
                    data = dataselecionada,
                    tipo = tipoString,
                    hora = horaformatada,
                    categoria = categoriaSelecionada
                )

                repositorio.salvarTransacao(transacaoParaSalvar) { sucesso, mensagemErro ->
                    if (sucesso) {
                        Toast.makeText(this, "Salvo Com Sucesso!", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Erro: $mensagemErro", Toast.LENGTH_LONG).show()
                    }
                }
                //Limpar Tela
                etvalor.text.clear()
                etdescricao.text.clear()
                etdata.text.clear()
                rgtipo.check(R.id.rbcredito)
                spCategoria.setSelection(0)
            } else {
                Toast.makeText(this, "Preencha Todos os Campos", Toast.LENGTH_LONG).show()
            }
        }

        btlistar.setOnClickListener {
            val intent = Intent(this@MainActivity, ExtratoActivity::class.java)
            startActivity(intent)
        }
        btSair.setOnClickListener {
            finishAffinity()
        }
    }
}