package com.example.gerenciador_fluxo_investimentos

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gerenciador_fluxo_investimentos.databinding.ActivityHistoricoBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class HistoricoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoricoBinding
    private lateinit var banco: SQLiteDatabase
    private val moeda: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHistoricoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = SQLiteDatabase.openOrCreateDatabase(
            this.getDatabasePath("banco.db"),
            null
        )

        binding.cbAporte.setOnCheckedChangeListener { _, _ -> carregarHistorico() }
        binding.cbResgate.setOnCheckedChangeListener { _, _ -> carregarHistorico() }
        binding.cbRealocacao.setOnCheckedChangeListener { _, _ -> carregarHistorico() }
        binding.cbReinvestimento.setOnCheckedChangeListener { _, _ -> carregarHistorico() }

        binding.btnVoltar.setOnClickListener {
            finish()
        }

        carregarHistorico()
    }

    private fun carregarHistorico() {
        val tipos = mutableListOf<String>()

        if (binding.cbAporte.isChecked) {
            tipos.add("APORTE")
        }
        if (binding.cbResgate.isChecked) {
            tipos.add("RESGATE")
        }
        if (binding.cbRealocacao.isChecked) {
            tipos.add("REALOCACAO")
        }
        if (binding.cbReinvestimento.isChecked) {
            tipos.add("REINVESTIMENTO")
        }

        val filtro = if (tipos.isEmpty()) {
            ""
        } else {
            " WHERE tipo_operacao IN (" + tipos.joinToString(", ") { "?" } + ")"
        }
        val argumentos = if (tipos.isEmpty()) null else tipos.toTypedArray()

        val movimentacoes = mutableListOf<String>()

        banco.rawQuery(
            "SELECT tipo_operacao, valor, ativo, data_operacao FROM movimentacao" +
            filtro +
            " ORDER BY data_operacao DESC, _id DESC",
            argumentos
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val tipo = cursor.getString(0) ?: "-"
                val valor = cursor.getDouble(1)
                val ativo = cursor.getString(2)
                val data = cursor.getString(3)
                val nomeAtivo = if (ativo.isNullOrEmpty()) "Sem ativo" else ativo

                movimentacoes.add(
                    "$tipo  •  ${moeda.format(valor)}\n" +
                    "$nomeAtivo  •  ${formatarData(data)}"
                )
            }
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            movimentacoes
        )
        binding.lvMovimentacoes.adapter = adapter

        binding.tvVazio.visibility = if (movimentacoes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun formatarData(data: String?): String {
        if (data.isNullOrEmpty()) {
            return "-"
        }

        return try {
            val formatoBanco = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val formatoTela = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val dataConvertida = formatoBanco.parse(data)

            if (dataConvertida != null) {
                formatoTela.format(dataConvertida)
            } else {
                data
            }
        } catch (e: Exception) {
            data
        }
    }
}
