package com.example.ahorcado_flipante.controlador

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.modelo.ProgresoNiveles
import com.example.ahorcado_flipante.utilidades.respetarBarrasDelSistema

class PantallaNiveles : AppCompatActivity() {

    companion object {
        const val EXTRA_CATEGORIA = "categoria"
        const val TOTAL_NIVELES = 6
    }

    private lateinit var categoria: String
    private lateinit var grid: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_niveles)
        respetarBarrasDelSistema()

        categoria = intent.getStringExtra(EXTRA_CATEGORIA) ?: "Memes"
        grid = findViewById(R.id.gridNiveles)

        findViewById<TextView>(R.id.tvTitulo).text = categoria
        // btnAtras en el XML es un TextView con la flecha "←", no un ImageButton.
        // Si se busca como ImageButton la app se cierra al entrar a esta pantalla.
        findViewById<View>(R.id.btnAtras).setOnClickListener { finish() }
    }

    // Se redibuja al volver de jugar un nivel, para reflejar el nuevo progreso
    override fun onResume() {
        super.onResume()
        construirNiveles()
    }

    private fun construirNiveles() {
        grid.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (nivel in 1..TOTAL_NIVELES) {
            val item = inflater.inflate(R.layout.item_nivel, grid, false)

            val tvNumero = item.findViewById<TextView>(R.id.tvNumero)
            val tvEstrellas = item.findViewById<TextView>(R.id.tvEstrellas)
            val ivCandado = item.findViewById<View>(R.id.ivCandado)

            tvNumero.text = nivel.toString()

            val desbloqueado = ProgresoNiveles.estaDesbloqueado(this, categoria, nivel)
            val estrellas = ProgresoNiveles.estrellas(this, categoria, nivel)

            if (desbloqueado) {
                // Rojo-naranja con número blanco
                item.setBackgroundResource(R.drawable.bg_boton_categoria)
                tvNumero.setTextColor(0xFFFFFFFF.toInt())
                ivCandado.visibility = View.GONE

                if (estrellas > 0) {
                    // Completado: muestra estrellas
                    tvEstrellas.text = "★".repeat(estrellas) + "☆".repeat(3 - estrellas)
                    tvEstrellas.visibility = View.VISIBLE
                } else {
                    // Siguiente por jugar: sin estrellas
                    tvEstrellas.visibility = View.GONE
                }

                item.setOnClickListener { abrirNivel(nivel) }
            } else {
                // Bloqueado: beige con candado
                item.setBackgroundResource(R.drawable.bg_nivel_bloqueado)
                tvNumero.setTextColor(getColor(R.color.nivel_bloqueado_texto))
                tvEstrellas.visibility = View.GONE
                ivCandado.visibility = View.VISIBLE

                item.setOnClickListener {
                    Toast.makeText(
                        this,
                        "Debes completar el nivel anterior para desbloquear este",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            // Posición en la rejilla: 2 columnas que se reparten el ancho
            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                height = dp(104)
                setMargins(dp(8), dp(8), dp(8), dp(14))
            }
            item.layoutParams = params

            grid.addView(item)
        }
    }

    private fun abrirNivel(nivel: Int) {
        // Mando la categoría y el número de nivel para que el juego sepa qué palabra cargar
        val intent = Intent(this, PantallaJuego::class.java)
        intent.putExtra(PantallaJuego.EXTRA_CATEGORIA, categoria)
        intent.putExtra(PantallaJuego.EXTRA_NIVEL, nivel)
        startActivity(intent)
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()
}