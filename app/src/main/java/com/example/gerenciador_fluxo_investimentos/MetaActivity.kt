package com.example.gerenciador_fluxo_investimentos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gerenciador_fluxo_investimentos.databinding.ActivityMetaBinding
import java.text.NumberFormat
import java.util.Locale

class MetaActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "configuracoes_investimentos"
        const val KEY_META_ATIVA = "meta_ativa"
        const val KEY_META_VALOR = "meta_valor"
    }

    private lateinit var binding: ActivityMetaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMetaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        binding.toggleMeta.isChecked = prefs.getBoolean(KEY_META_ATIVA, false)
        binding.edtMeta.setText(prefs.getString(KEY_META_VALOR, "") ?: "")

        atualizarMetaAtual()

        binding.btnSalvarMeta.setOnClickListener {
            salvarMeta()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun converterValor(texto: String): Double? {
        val valorNormalizado = if (texto.contains(",") && texto.contains(".")) {
            texto.replace(".", "").replace(",", ".")
        } else {
            texto.replace(",", ".")
        }
        return valorNormalizado.toDoubleOrNull()
    }

    private fun salvarMeta() {
        val valor = converterValor(binding.edtMeta.text.toString())
        val ativa = binding.toggleMeta.isChecked

        if (ativa && (valor == null || valor <= 0)) {
            Toast.makeText(this, "Insira um valor de meta maior que zero!", Toast.LENGTH_LONG).show()
            return
        }

        val editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
        editor.putBoolean(KEY_META_ATIVA, ativa)
        if (valor != null && valor > 0) {
            editor.putString(KEY_META_VALOR, valor.toString())
        }
        editor.apply()

        if (ativa) {
            Toast.makeText(this, "Meta salva!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Meta desativada!", Toast.LENGTH_SHORT).show()
        }

        atualizarMetaAtual()
    }

    private fun atualizarMetaAtual() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val ativa = prefs.getBoolean(KEY_META_ATIVA, false)
        val valor = prefs.getString(KEY_META_VALOR, "0")?.toDoubleOrNull() ?: 0.0
        val moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

        binding.tvMetaAtual.text = when {
            valor <= 0 -> "Meta atual: nenhuma meta cadastrada."
            ativa -> "Meta atual: ${moeda.format(valor)} (ativa)"
            else -> "Meta atual: ${moeda.format(valor)} (desativada)"
        }
    }
}
