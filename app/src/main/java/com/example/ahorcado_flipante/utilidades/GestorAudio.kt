package com.example.ahorcado_flipante.utilidades

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.ahorcado_flipante.modelo.Configuracion

/**
 * Clase GestorAudio del diagrama: música de fondo y efectos al elegir letra.
 *
 * Efectos: por ahora usamos los tonos que ya trae Android (ToneGenerator),
 * así no hace falta tener archivos de sonido todavía.
 *
 * Música: cuando tengamos la canción, se pone en app/src/main/res/raw/musica_fondo.mp3
 * (la carpeta raw se crea con clic derecho en res > New > Android Resource Directory > raw).
 * Mientras no exista el archivo, simplemente no suena nada y la app no truena.
 */
object GestorAudio {

    private var tonos: ToneGenerator? = null
    private var musica: MediaPlayer? = null

    fun efectoCorrecto(context: Context) {
        if (Configuracion.sonidoActivo(context)) tono(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    fun efectoIncorrecto(context: Context) {
        if (Configuracion.sonidoActivo(context)) tono(ToneGenerator.TONE_PROP_NACK, 200)
        vibrar(context, 120)
    }

    fun efectoGanar(context: Context) {
        if (Configuracion.sonidoActivo(context)) tono(ToneGenerator.TONE_PROP_ACK, 300)
    }

    fun efectoPerder(context: Context) {
        if (Configuracion.sonidoActivo(context)) tono(ToneGenerator.TONE_SUP_ERROR, 400)
        vibrar(context, 400)
    }

    private fun tono(tipo: Int, duracionMs: Int) {
        try {
            if (tonos == null) tonos = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            tonos?.startTone(tipo, duracionMs)
        } catch (e: RuntimeException) {
            // En algunos emuladores no se puede crear el ToneGenerator, solo lo ignoramos
        }
    }

    private fun vibrar(context: Context, duracionMs: Long) {
        if (!Configuracion.vibracionActiva(context)) return
        val vibrador = context.getSystemService(Vibrator::class.java) ?: return
        vibrador.vibrate(VibrationEffect.createOneShot(duracionMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun reproducirMusica(context: Context) {
        if (!Configuracion.musicaActiva(context)) {
            pausarMusica()
            return
        }
        if (musica == null) {
            // Busco el archivo por nombre para que compile aunque todavía no exista
            @Suppress("DiscouragedApi")
            val id = context.resources.getIdentifier("musica_fondo", "raw", context.packageName)
            if (id == 0) return
            musica = MediaPlayer.create(context.applicationContext, id)
            musica?.isLooping = true
            musica?.setVolume(0.4f, 0.4f)
        }
        if (musica?.isPlaying == false) musica?.start()
    }

    fun pausarMusica() {
        if (musica?.isPlaying == true) musica?.pause()
    }
}
