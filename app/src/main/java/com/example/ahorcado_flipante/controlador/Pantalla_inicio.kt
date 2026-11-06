package com.example.ahorcado_flipante.controlador

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R

class Pantalla_inicio : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Conecta esta clase con tu layout
        setContentView(R.layout.pantalla_inicio)

        // Busca el botón y le asigna una acción
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        btnPlay.setOnClickListener {
            Toast.makeText(this, "¡A jugar!", Toast.LENGTH_SHORT).show()
        }
    }
}