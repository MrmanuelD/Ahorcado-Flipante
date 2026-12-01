package com.example.ahorcado_flipante.controlador

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.modelo.Configuracion
import com.example.ahorcado_flipante.utilidades.GestorAudio
import com.example.ahorcado_flipante.utilidades.respetarBarrasDelSistema
import com.google.android.material.switchmaterial.SwitchMaterial

class Pantalla_configuracion : AppCompatActivity() {

    private lateinit var swSonido: SwitchMaterial
    private lateinit var swMusica: SwitchMaterial
    private lateinit var swVibracion: SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_configuracion)
        respetarBarrasDelSistema()

        swSonido = findViewById(R.id.swSonido)
        swMusica = findViewById(R.id.swMusica)
        swVibracion = findViewById(R.id.swVibracion)

        // Pongo los switches como se guardaron la última vez
        // (si nunca se ha guardado, quedan como en el XML)
        swSonido.isChecked = Configuracion.sonidoActivo(this)
        swMusica.isChecked = Configuracion.musicaActiva(this)
        swVibracion.isChecked = Configuracion.vibracionActiva(this)

        findViewById<View>(R.id.btnGuardar).setOnClickListener { guardar() }
        findViewById<View>(R.id.btnVolver).setOnClickListener { finish() }
    }

    private fun guardar() {
        Configuracion.guardar(this, swSonido.isChecked, swMusica.isChecked, swVibracion.isChecked)

        // Aplico el cambio de música de una vez para que se note
        GestorAudio.reproducirMusica(this)

        Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
        finish()
    }
}
