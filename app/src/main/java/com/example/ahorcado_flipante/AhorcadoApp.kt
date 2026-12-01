package com.example.ahorcado_flipante

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.ahorcado_flipante.modelo.BaseDatos
import com.example.ahorcado_flipante.utilidades.GestorAudio

/**
 * Clase de la aplicación (se registra en el AndroidManifest con android:name).
 * La uso para que la música suene en TODAS las pantallas y se pause
 * cuando el usuario sale de la app (botón de inicio del celular).
 *
 * Cuento cuántas pantallas están visibles: si llega a 0, la app está en segundo plano.
 */
class AhorcadoApp : Application() {

    private var pantallasVisibles = 0

    override fun onCreate() {
        super.onCreate()

        // Abre (o crea la primera vez) la base de datos ahorcado.db
        BaseDatos.iniciar(this)

        registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                pantallasVisibles++
                GestorAudio.reproducirMusica(activity)
            }

            override fun onActivityStopped(activity: Activity) {
                pantallasVisibles--
                if (pantallasVisibles <= 0) {
                    pantallasVisibles = 0
                    GestorAudio.pausarMusica()
                }
            }

            // Estos no los necesitamos pero la interfaz obliga a ponerlos
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
