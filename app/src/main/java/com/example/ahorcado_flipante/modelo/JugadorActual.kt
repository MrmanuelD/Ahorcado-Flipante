package com.example.ahorcado_flipante.modelo

import android.content.Context

/**
 * Recuerda QUIÉN está jugando ahorita en el celular.
 * Solo guardo el id del jugador (en SharedPreferences); el nombre y el progreso
 * están en la base de datos (tablas jugadores y progreso).
 */
object JugadorActual {

    private const val PREFS = "sesion"
    private const val JUGADOR_ID = "jugador_id"
    const val NINGUNO = -1L

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Id del jugador actual, o NINGUNO si todavía no ha elegido. */
    fun id(context: Context): Long = prefs(context).getLong(JUGADOR_ID, NINGUNO)

    fun cambiar(context: Context, jugadorId: Long) {
        prefs(context).edit().putLong(JUGADOR_ID, jugadorId).apply()
    }

    fun cerrarSesion(context: Context) {
        prefs(context).edit().remove(JUGADOR_ID).apply()
    }

    /** Regresa el jugador actual, o null si no hay o si ya lo borraron de la base. */
    fun obtener(context: Context): BaseDatos.Jugador? {
        val id = id(context)
        if (id == NINGUNO) return null
        return BaseDatos.obtener(context).obtenerJugador(id)
    }
}
