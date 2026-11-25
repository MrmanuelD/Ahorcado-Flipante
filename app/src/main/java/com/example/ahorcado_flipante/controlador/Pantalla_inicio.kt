package com.example.ahorcado_flipante.controlador

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.PantallaCategorias
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.respetarBarrasDelSistema

class Pantalla_inicio : AppCompatActivity() {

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
    }
}
