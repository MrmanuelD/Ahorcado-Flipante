package com.example.ahorcado_flipante

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Menú de categorías (CU2). Usa el diseño pantallacategorias.xml. */
class PantallaCategorias : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantallacategorias)
        respetarBarrasDelSistema()

        findViewById<View>(R.id.btnAtras).setOnClickListener { finish() }

        // Lista con los ids de los 8 botones del XML
        val botones = listOf(
            R.id.btnInternet, R.id.btnCultura, R.id.btnComida, R.id.btnSistemas,
            R.id.btnPaises, R.id.btnMemes, R.id.btnFamosos, R.id.btnObjetos
        )

        // A cada botón le pongo el mismo click. Uso el texto del botón como nombre
        // de la categoría, así no tengo que escribir los nombres dos veces.
        for (id in botones) {
            val boton = findViewById<TextView>(id)
            boton.setOnClickListener { abrirNiveles(boton.text.toString()) }
        }
    }

    private fun abrirNiveles(categoria: String) {
        val intent = Intent(this, PantallaNiveles::class.java)
        intent.putExtra(PantallaNiveles.EXTRA_CATEGORIA, categoria)
        startActivity(intent)
    }
}
