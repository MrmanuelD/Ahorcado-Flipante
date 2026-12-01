package com.example.ahorcado_flipante.modelo

import android.content.Context

/**
 * Progreso de niveles por categoría DEL JUGADOR ACTUAL.
 * Se guarda en la base de datos (tabla "progreso" de BaseDatos).
 * Estrellas: 0 = no completado, 1 a 3 = completado con esa calificación.
 *
 * Dejé las mismas funciones que antes para no tener que cambiar las pantallas:
 * por dentro usan JugadorActual para saber de quién es el progreso.
 */
object ProgresoNiveles {

    private fun bd(context: Context) = BaseDatos.obtener(context)

    fun estrellas(context: Context, categoria: String, nivel: Int): Int {
        val jugador = JugadorActual.id(context)
        if (jugador == JugadorActual.NINGUNO) return 0
        return bd(context).obtenerEstrellas(jugador, categoria, nivel)
    }

    fun estaCompletado(context: Context, categoria: String, nivel: Int): Boolean =
        estrellas(context, categoria, nivel) > 0

    /** El nivel 1 siempre está libre; el N requiere haber completado el N-1. */
    fun estaDesbloqueado(context: Context, categoria: String, nivel: Int): Boolean =
        nivel == 1 || estaCompletado(context, categoria, nivel - 1)

    /** Llama esto cuando el jugador gane un nivel. Conserva la mejor calificación. */
    fun marcarCompletado(context: Context, categoria: String, nivel: Int, estrellas: Int) {
        val jugador = JugadorActual.id(context)
        if (jugador == JugadorActual.NINGUNO) return
        bd(context).guardarEstrellas(jugador, categoria, nivel, estrellas.coerceIn(1, 3))
    }

    /** Borra el progreso del jugador actual (los demás jugadores no se tocan). */
    fun reiniciar(context: Context) {
        val jugador = JugadorActual.id(context)
        if (jugador == JugadorActual.NINGUNO) return
        bd(context).reiniciarProgreso(jugador)
    }
}
