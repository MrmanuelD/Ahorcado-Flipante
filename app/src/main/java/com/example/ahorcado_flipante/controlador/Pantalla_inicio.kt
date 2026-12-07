package com.example.ahorcado_flipante.controlador

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.modelo.BancoPalabras
import com.example.ahorcado_flipante.utilidades.GestorAudio
import com.example.ahorcado_flipante.utilidades.respetarBarrasDelSistema

class Pantalla_inicio : AppCompatActivity() {

    // Para el truco secreto: toques seguidos sobre el personaje con sombrero
    private var toquesPersonaje = 0
    private var ultimoToque = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Conecta esta clase con tu layout
        setContentView(R.layout.pantalla_inicio)
        respetarBarrasDelSistema()

        // Busca el botón y le asigna una acción: ahora sí abre el menú de categorías (CU1)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        btnPlay.setOnClickListener {
            startActivity(Intent(this, PantallaCategorias::class.java))
        }

        // Engrane de arriba a la derecha para ir a la configuración
        val btnConfiguracion = findViewById<TextView>(R.id.btnConfiguracion)
        btnConfiguracion.setOnClickListener {
            startActivity(Intent(this, Pantalla_configuracion::class.java))
        }

        // NIVEL SECRETO: tocar 7 veces seguidas al personaje con sombrero
        findViewById<View>(R.id.personaje).setOnClickListener { toquePersonaje(it) }
    }

    /**
     * Cuenta los toques al personaje. Si pasan más de 1.5 segundos entre un toque y otro,
     * la cuenta vuelve a empezar. Al llegar a 7 abre el nivel secreto.
     * No muestra ningún mensaje antes de llegar a 7 para que nadie sospeche.
     */
    private fun toquePersonaje(personaje: View) {
        val ahora = System.currentTimeMillis()
        toquesPersonaje = if (ahora - ultimoToque > 1500) 1 else toquesPersonaje + 1
        ultimoToque = ahora

        if (toquesPersonaje < 7) return
        toquesPersonaje = 0

        // El personaje da una vuelta completa y luego se abre el nivel secreto
        GestorAudio.efectoGanar(this)
        personaje.isEnabled = false
        personaje.animate()
            .rotationBy(360f)
            .setDuration(500)
            .withEndAction {
                personaje.rotation = 0f
                personaje.isEnabled = true
                abrirNivelSecreto()
            }
            .start()
    }

    private fun abrirNivelSecreto() {
        val intent = Intent(this, PantallaJuego::class.java)
        intent.putExtra(PantallaJuego.EXTRA_CATEGORIA, BancoPalabras.CATEGORIA_SECRETA)
        intent.putExtra(PantallaJuego.EXTRA_NIVEL, BancoPalabras.NIVEL_SECRETO)
        startActivity(intent)
    }
}