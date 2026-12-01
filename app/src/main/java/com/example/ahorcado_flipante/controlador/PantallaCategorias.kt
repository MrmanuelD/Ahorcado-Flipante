package com.example.ahorcado_flipante.controlador

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.modelo.BaseDatos
import com.example.ahorcado_flipante.modelo.JugadorActual
import com.example.ahorcado_flipante.utilidades.respetarBarrasDelSistema
import com.example.ahorcado_flipante.vista.SelectorJugador

/** Menú de categorías (CU2). Usa el diseño pantallacategorias.xml. */
class PantallaCategorias : AppCompatActivity() {

    private lateinit var tvJugador: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantallacategorias)
        respetarBarrasDelSistema()

        findViewById<View>(R.id.btnAtras).setOnClickListener { finish() }

        // Jugador: si todavía no hay uno elegido, le pido que elija o se registre
        tvJugador = findViewById(R.id.tvJugador)
        tvJugador.setOnClickListener {
            SelectorJugador.mostrar(this, obligatorio = false) { mostrarJugador(it) }
        }
        val jugador = JugadorActual.obtener(this)
        if (jugador == null) {
            SelectorJugador.mostrar(this, obligatorio = true) { mostrarJugador(it) }
        } else {
            mostrarJugador(jugador)
        }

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

    private fun mostrarJugador(jugador: BaseDatos.Jugador) {
        tvJugador.text = "Jugador: ${jugador.nombre}  ·  Cambiar"
    }

    private fun abrirNiveles(categoria: String) {
        // Por si cerró la ventana sin elegir jugador
        if (JugadorActual.obtener(this) == null) {
            SelectorJugador.mostrar(this, obligatorio = true) { mostrarJugador(it) }
            return
        }
        val intent = Intent(this, PantallaNiveles::class.java)
        intent.putExtra(PantallaNiveles.EXTRA_CATEGORIA, categoria)
        startActivity(intent)
    }
}
