package com.example.ahorcado_flipante.modelo

import android.content.Context

/**
 * Guarda las opciones de la pantalla de configuración (sonido, música y vibración)
 * con SharedPreferences, igual que ProgresoNiveles guarda las estrellas.
 */
object Configuracion {

    private const val PREFS = "configuracion"
    private const val SONIDO = "sonido"
    private const val MUSICA = "musica"
    private const val VIBRACION = "vibracion"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // Los valores por defecto son los mismos que tienen los switches en el XML
    fun sonidoActivo(context: Context) = prefs(context).getBoolean(SONIDO, true)
    fun musicaActiva(context: Context) = prefs(context).getBoolean(MUSICA, true)
    fun vibracionActiva(context: Context) = prefs(context).getBoolean(VIBRACION, false)

    fun guardar(context: Context, sonido: Boolean, musica: Boolean, vibracion: Boolean) {
        prefs(context).edit()
            .putBoolean(SONIDO, sonido)
            .putBoolean(MUSICA, musica)
            .putBoolean(VIBRACION, vibracion)
            .apply()
    }
}
