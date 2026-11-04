package com.example.ahorcado_flipante

import android.content.Context

/**
 * Guarda el progreso de niveles por categoría usando SharedPreferences.
 * Estrellas: 0 = no completado, 1 a 3 = completado con esa calificación.
 */
object ProgresoNiveles {

    private const val PREFS = "progreso_niveles"

    private fun clave(categoria: String, nivel: Int) =
        "${categoria.lowercase()}_nivel_${nivel}_estrellas"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun estrellas(context: Context, categoria: String, nivel: Int): Int =
        prefs(context).getInt(clave(categoria, nivel), 0)

    fun estaCompletado(context: Context, categoria: String, nivel: Int): Boolean =
        estrellas(context, categoria, nivel) > 0

    /** El nivel 1 siempre está libre; el N requiere haber completado el N-1. */
    fun estaDesbloqueado(context: Context, categoria: String, nivel: Int): Boolean =
        nivel == 1 || estaCompletado(context, categoria, nivel - 1)

    /** Llama esto cuando el jugador gane un nivel. Conserva la mejor calificación. */
    fun marcarCompletado(context: Context, categoria: String, nivel: Int, estrellas: Int) {
        val nuevas = estrellas.coerceIn(1, 3)
        val actuales = estrellas(context, categoria, nivel)
        if (nuevas > actuales) {
            prefs(context).edit().putInt(clave(categoria, nivel), nuevas).apply()
        }
    }

    fun reiniciar(context: Context) {
        prefs(context).edit().clear().apply()
    }
}