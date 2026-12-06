package com.example.gerenciador_fluxo_investimentos

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gerenciador_fluxo_investimentos.databinding.ActivityCadastroBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class CadastroActivity : AppCompatActivity() {
    private lateinit var banco: SQLiteDatabase
    private lateinit var  binding: ActivityCadastroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityCadastroBinding.inflate(layoutInflater)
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

        val spCategoria = findViewById<Spinner>(R.id.spAtivo)

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.categorias,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategoria.adapter = adapter

        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)

        btnCadastrar.setOnClickListener {
            cadastrarMovimentacao()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }


    private fun recebeDadosCadastro(): ContentValues? {
        val operacao = when (binding.rgTipoOperacao.checkedRadioButtonId){
            binding.rbAporte.id -> "APORTE"
            binding.rbResgate.id -> "RESGATE"
            binding.rbDividendos.id -> "REINVESTIMENTO"
            binding.rbRealocacao.id -> "REALOCACAO"
            else -> null
        }

        if (operacao == null){
            Toast.makeText(this, "Selecione um tipo de operação!", Toast.LENGTH_LONG).show()
            return null
        }


        val valor = converterValor(binding.edtValor.text.toString())
        if (valor == null || valor <= 0){
            Toast.makeText(this, "Insira um valor maior que zero!", Toast.LENGTH_LONG).show()
            return null
        }

        if (binding.spAtivo.selectedItemPosition == 0){
            Toast.makeText(this, "Selecione uma categoria!", Toast.LENGTH_LONG).show()
            return null
        }

        val dadosCadastro = ContentValues()
        dadosCadastro.put("valor", valor)
        dadosCadastro.put("descricao", binding.edtDescricao.text.toString())
        dadosCadastro.put("tipo_operacao", operacao)
        dadosCadastro.put("categoria", binding.spAtivo.selectedItem.toString())
        dadosCadastro.put("ativo", binding.edtAtivo.text.toString())
        dadosCadastro.put(
            "data_operacao",
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        )

        return dadosCadastro
    }

    private fun converterValor(texto: String): Double? {
        val valorNormalizado = if (texto.contains(",") && texto.contains(".")) {
            texto.replace(".", "").replace(",", ".")
        } else {
            texto.replace(",", ".")
        }
        return valorNormalizado.toDoubleOrNull()
    }

    private fun cadastrarMovimentacao(){
        val dados = recebeDadosCadastro() ?: return
        val id = banco.insert("movimentacao", null, dados)

        if (id == -1L) {
            Toast.makeText(this, "Erro ao salvar a movimentação.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Movimentação salva!", Toast.LENGTH_SHORT).show()
            limparCampos()
        }
    }

    private fun limparCampos() {
        binding.edtValor.text.clear()
        binding.edtAtivo.text.clear()
        binding.edtDescricao.text.clear()
        binding.rgTipoOperacao.clearCheck()
        binding.spAtivo.setSelection(0)
    }
}
