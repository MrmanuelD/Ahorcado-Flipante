package com.example.ahorcado_flipante.utilidades

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.ahorcado_flipante.modelo.Configuracion

/**
 * Clase GestorAudio del diagrama: música de fondo y efectos al elegir letra.
 *
 * Efectos: se reproducen con SoundPool desde app/src/main/res/raw/
 *   sonido_acierto, sonido_error, sonido_ganar, sonido_perder
 * Si falta alguno de esos archivos, se usa el tono de Android (ToneGenerator)
 * para que la app no truene.
 *
 * Música: app/src/main/res/raw/musica_fondo.mp3 (opcional).
 */
object GestorAudio {

    // Nombres de los archivos en res/raw (sin la extensión .mp3)
    private const val S_CORRECTO = "sonido_acierto"
    private const val S_ERROR = "sonido_error"
    private const val S_GANAR = "sonido_ganar"
    private const val S_PERDER = "sonido_perder"

    private var tonos: ToneGenerator? = null
    private var musica: MediaPlayer? = null

    // SoundPool: sirve para efectos cortos que se repiten rápido
    private var pool: SoundPool? = null
    private val sonidos = mutableMapOf<String, Int>()   // nombre -> id dentro del pool
    private val cargados = mutableSetOf<Int>()          // ids que ya terminaron de cargar

    fun efectoCorrecto(context: Context) =
        efecto(context, S_CORRECTO, ToneGenerator.TONE_PROP_BEEP, 120)

    fun efectoIncorrecto(context: Context) {
        efecto(context, S_ERROR, ToneGenerator.TONE_PROP_NACK, 200)
        vibrar(context, 120)
    }

    fun efectoGanar(context: Context) =
        efecto(context, S_GANAR, ToneGenerator.TONE_PROP_ACK, 300)

    fun efectoPerder(context: Context) {
        efecto(context, S_PERDER, ToneGenerator.TONE_SUP_ERROR, 400)
        vibrar(context, 400)
    }

    /** Reproduce el archivo; si no existe o no ha cargado, usa el tono de respaldo. */
    private fun efecto(context: Context, nombre: String, tonoRespaldo: Int, duracionMs: Int) {
        if (!Configuracion.sonidoActivo(context)) return
        iniciarPool(context)

        val id = sonidos[nombre]
        if (id != null && id in cargados) {
            pool?.play(id, 1f, 1f, 1, 0, 1f)
        } else {
            tono(tonoRespaldo, duracionMs)
        }
    }

    /** Carga los sonidos una sola vez. Busca por nombre para que compile aunque falte alguno. */
    private fun iniciarPool(context: Context) {
        if (pool != null) return

        val atributos = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val nuevo = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(atributos)
            .build()
        nuevo.setOnLoadCompleteListener { _, id, estado ->
            if (estado == 0) cargados.add(id)
        }

        for (nombre in listOf(S_CORRECTO, S_ERROR, S_GANAR, S_PERDER)) {
            @Suppress("DiscouragedApi")
            val recurso = context.resources.getIdentifier(nombre, "raw", context.packageName)
            if (recurso != 0) {
                sonidos[nombre] = nuevo.load(context.applicationContext, recurso, 1)
            }
        }
        pool = nuevo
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