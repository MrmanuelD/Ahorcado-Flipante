package com.example.ahorcado_flipante.utilidades

import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/**
 * En los Android nuevos la app se dibuja hasta debajo de la barra de estado
 * (la de la hora y la batería) y de la barra de navegación de abajo.
 * Con esta función le sumo ese espacio al padding que ya tenía la pantalla,
 * así el marco redondeado no queda tapado.
 *
 * Se llama justo después de setContentView en cada pantalla.
 */
fun AppCompatActivity.respetarBarrasDelSistema() {
    val raiz = findViewById<ViewGroup>(android.R.id.content).getChildAt(0)

    // Guardo el padding original del XML para no perderlo
    val izq = raiz.paddingLeft
    val arriba = raiz.paddingTop
    val der = raiz.paddingRight
    val abajo = raiz.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        vista.setPadding(izq + barras.left, arriba + barras.top, der + barras.right, abajo + barras.bottom)
        insets
    }

    // El fondo es crema (claro), entonces los íconos de la barra deben ser oscuros
    val controlador = WindowCompat.getInsetsController(window, raiz)
    controlador.isAppearanceLightStatusBars = true
    controlador.isAppearanceLightNavigationBars = true
}

/** Convierte dp a pixeles, porque los LayoutParams en código van en pixeles. */
fun AppCompatActivity.dp(valor: Int): Int =
    (valor * resources.displayMetrics.density).toInt()
