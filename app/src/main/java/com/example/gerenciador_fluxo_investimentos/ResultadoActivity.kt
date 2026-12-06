package com.example.gerenciador_fluxo_investimentos

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gerenciador_fluxo_investimentos.databinding.ActivityResultadoBinding
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class ResultadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoBinding
    private lateinit var banco: SQLiteDatabase
    private val moeda: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityResultadoBinding.inflate(layoutInflater)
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
//        Abrir o spinner de meses no mês atual
        binding.spinner.setSelection(Calendar.getInstance().get(Calendar.MONTH))


        binding.btnEnviarResultado.setOnClickListener {
            exibirResultado()
        }

        binding.togglePeriodo.setOnCheckedChangeListener { _, checked ->
            binding.spinner.isEnabled = !checked
            exibirResultado()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    fun getResultadoMes(): String {
        return String.format("%02d", binding.spinner.selectedItemPosition + 1)
    }

    fun consultarResultadoMes(mes: String): Cursor {
        val ano = Calendar.getInstance().get(Calendar.YEAR).toString()

         val cursor = banco.rawQuery(
            "SELECT tipo_operacao, SUM(valor) FROM movimentacao " +
            "WHERE  strftime('%m', data_operacao) = ? " +
            "AND strftime('%Y', data_operacao) = ? " +
            "GROUP BY tipo_operacao",
            arrayOf(mes, ano))
        return cursor
    }

    fun consultarResultadoAno(): Cursor {
        val ano = Calendar.getInstance().get(Calendar.YEAR).toString()

        return banco.rawQuery(
            "SELECT tipo_operacao, SUM(valor) FROM movimentacao " +
            "WHERE strftime('%Y', data_operacao) = ? " +
            "GROUP BY tipo_operacao",
            arrayOf(ano)
        )
    }

    fun exibirResultado() {
        if (binding.togglePeriodo.isChecked) {
            exibirResultadoAno()
        } else {
            exibirResultadoMes()
        }
    }

    fun exibirResultadoMes(){
        val totais = somarTotais(consultarResultadoMes(getResultadoMes()))
        val meta = metaMensal()
        exibirTotais(totais, meta, "Meta mensal: ${moeda.format(meta)}")
    }

    fun exibirResultadoAno() {
        val totais = somarTotais(consultarResultadoAno())
        val meta = metaMensal()
        exibirTotais(
            totais,
            meta * 12,
            "Meta anual (12 x meta mensal): ${moeda.format(meta * 12)}"
        )
    }

    private fun somarTotais(cursor: Cursor): DoubleArray {
        val totais = doubleArrayOf(0.0, 0.0, 0.0, 0.0)

        cursor.use {
            while (it.moveToNext()){
                val soma = it.getDouble(1)
                when (it.getString(0)){
                    "APORTE" -> totais[0] = soma
                    "RESGATE" -> totais[1] = soma
                    "REALOCACAO" -> totais[2] = soma
                    "REINVESTIMENTO" -> totais[3] = soma
                }
            }
        }

        return totais
    }

    private fun exibirTotais(totais: DoubleArray, metaComparacao: Double, textoMeta: String) {
        val aportes = totais[0]
        val resgates = totais[1]
        val realocacoes = totais[2]
        val reinvestimentos = totais[3]
        val aporteLiquido = aportes - resgates

        binding.tvAportes.text = moeda.format(aportes)
        binding.tvResgates.text = moeda.format(resgates)
        binding.tvRealocacoes.text = moeda.format(realocacoes)
        binding.tvReinvestimentos.text = moeda.format(reinvestimentos)
        binding.tvAporteLiquido.text = moeda.format(aporteLiquido)

        if (metaAtiva() && metaComparacao > 0) {
            binding.tvMeta.text = textoMeta

            if (aporteLiquido >= metaComparacao) {
                binding.tvSituacao.text = "Meta atingida"
            } else {
                val falta = metaComparacao - aporteLiquido
                binding.tvSituacao.text = "Abaixo da meta (faltam ${moeda.format(falta)})"
            }
        } else {
            binding.tvMeta.text = "Meta desativada"
            binding.tvSituacao.text = "Ative a meta na tela Meta mensal."
        }
    }

    private fun metaAtiva(): Boolean {
        val prefs = getSharedPreferences(MetaActivity.PREFS_NAME, MODE_PRIVATE)
        return prefs.getBoolean(MetaActivity.KEY_META_ATIVA, false)
    }

    private fun metaMensal(): Double {
        val prefs = getSharedPreferences(MetaActivity.PREFS_NAME, MODE_PRIVATE)
        return prefs.getString(MetaActivity.KEY_META_VALOR, "0")?.toDoubleOrNull() ?: 0.0
    }
}
