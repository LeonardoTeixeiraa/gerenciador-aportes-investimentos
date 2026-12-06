package com.example.gerenciador_fluxo_investimentos

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import android.database.sqlite.SQLiteDatabase
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var banco: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        banco = SQLiteDatabase.openOrCreateDatabase(
            this.getDatabasePath("banco.db"),
            null
        )

        banco.execSQL("CREATE TABLE IF NOT EXISTS " +
        "movimentacao (_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
        "valor REAL NOT NULL, " +
        "descricao TEXT, " +
        "tipo_operacao TEXT NOT NULL, " +
        "categoria TEXT NOT NULL, " +
        "ativo TEXT, " +
        "data_operacao TEXT DEFAULT CURRENT_TIMESTAMP)"
        )

        val btnCadastrar = findViewById<Button>(R.id.btnCadastro)
        val btnResultado = findViewById<Button>(R.id.btnResultado)
        val btnHistorico = findViewById<Button>(R.id.btnHistorico)
        val btnMeta = findViewById<Button>(R.id.btnMeta)

        btnCadastrar.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        btnResultado.setOnClickListener {
            startActivity(Intent(this, ResultadoActivity::class.java))
        }

        btnHistorico.setOnClickListener {
            startActivity(Intent(this, HistoricoActivity::class.java))
        }

        btnMeta.setOnClickListener {
            startActivity(Intent(this, MetaActivity::class.java))
        }
    }

}