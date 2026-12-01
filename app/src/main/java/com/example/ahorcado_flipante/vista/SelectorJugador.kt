package com.example.ahorcado_flipante.vista

import android.content.DialogInterface
import android.text.InputFilter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.modelo.BaseDatos
import com.example.ahorcado_flipante.modelo.JugadorActual
import com.example.ahorcado_flipante.utilidades.dp
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Ventanas para elegir, crear y borrar jugadores.
 * Se hacen en código con MaterialAlertDialogBuilder para no tener que crear más XML.
 *
 * obligatorio = true cuando todavía no hay jugador: no se puede cerrar sin elegir uno.
 * alElegir se llama cuando el jugador queda seleccionado.
 */
object SelectorJugador {

    private const val MAX_LETRAS_NOMBRE = 15

    fun mostrar(
        activity: AppCompatActivity,
        obligatorio: Boolean,
        alElegir: (BaseDatos.Jugador) -> Unit
    ) {
        val bd = BaseDatos.obtener(activity)
        val jugadores = bd.obtenerJugadores()

        // Si no hay nadie todavía, voy directo a pedir el nombre
        if (jugadores.isEmpty()) {
            pedirNombre(activity, obligatorio, alElegir)
            return
        }

        val actual = JugadorActual.id(activity)
        // Cada renglón muestra el nombre y sus estrellas, por ejemplo "Ana   ★ 12"
        val opciones = jugadores.map { j ->
            val marca = if (j.id == actual) "  ✔" else ""
            "${j.nombre}   ★ ${j.estrellas}$marca"
        }.toMutableList()
        opciones.add("+ Nuevo jugador")

        val dialogo = MaterialAlertDialogBuilder(activity)
            .setTitle("¿Quién va a jugar?")
            .setItems(opciones.toTypedArray()) { _, posicion ->
                if (posicion == jugadores.size) {
                    pedirNombre(activity, obligatorio, alElegir)
                } else {
                    val elegido = jugadores[posicion]
                    JugadorActual.cambiar(activity, elegido.id)
                    alElegir(elegido)
                }
            }
            .setNeutralButton("Borrar jugador") { _, _ ->
                elegirParaBorrar(activity, jugadores) {
                    // Después de borrar vuelvo a mostrar la lista
                    mostrar(activity, obligatorio || JugadorActual.obtener(activity) == null, alElegir)
                }
            }

        if (!obligatorio) dialogo.setNegativeButton("Cancelar", null)
        dialogo.setCancelable(!obligatorio)
        dialogo.show()
    }

    private fun pedirNombre(
        activity: AppCompatActivity,
        obligatorio: Boolean,
        alElegir: (BaseDatos.Jugador) -> Unit
    ) {
        val campo = EditText(activity).apply {
            hint = "Tu nombre"
            isSingleLine = true
            filters = arrayOf(InputFilter.LengthFilter(MAX_LETRAS_NOMBRE))
        }
        // Le pongo margen al campo para que no quede pegado a la orilla de la ventana
        val contenedor = FrameLayout(activity).apply {
            val margen = activity.dp(24)
            setPadding(margen, activity.dp(8), margen, 0)
            addView(campo)
        }

        val builder = MaterialAlertDialogBuilder(activity)
            .setTitle("Nuevo jugador")
            .setView(contenedor)
            .setPositiveButton("Guardar", null) // el click lo pongo abajo para validar
            .setCancelable(!obligatorio)
        if (!obligatorio || BaseDatos.obtener(activity).obtenerJugadores().isNotEmpty()) {
            // Si cancela, regresa a la lista de jugadores
            builder.setNegativeButton("Cancelar") { _, _ ->
                if (obligatorio) mostrar(activity, true, alElegir)
            }
        }
        val dialogo = builder.create()

        dialogo.setOnShowListener {
            // Lo hago así para que la ventana NO se cierre si el nombre está mal
            dialogo.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val nombre = campo.text.toString().trim()
                val bd = BaseDatos.obtener(activity)
                when {
                    nombre.isEmpty() -> campo.error = "Escribe un nombre"
                    bd.existeNombre(nombre) -> campo.error = "Ya existe un jugador con ese nombre"
                    else -> {
                        val id = bd.agregarJugador(nombre)
                        if (id == -1L) {
                            campo.error = "No se pudo guardar, intenta otro nombre"
                        } else {
                            JugadorActual.cambiar(activity, id)
                            dialogo.dismiss()
                            Toast.makeText(activity, "¡Hola, $nombre!", Toast.LENGTH_SHORT).show()
                            alElegir(BaseDatos.Jugador(id, nombre))
                        }
                    }
                }
            }
        }
        dialogo.show()
    }

    private fun elegirParaBorrar(
        activity: AppCompatActivity,
        jugadores: List<BaseDatos.Jugador>,
        alTerminar: () -> Unit
    ) {
        val nombres = jugadores.map { it.nombre }.toTypedArray()
        MaterialAlertDialogBuilder(activity)
            .setTitle("¿A quién quieres borrar?")
            .setItems(nombres) { _, posicion ->
                val jugador = jugadores[posicion]
                MaterialAlertDialogBuilder(activity)
                    .setTitle("Borrar a ${jugador.nombre}")
                    .setMessage("Se borrará su progreso y su historial. No se puede deshacer.")
                    .setPositiveButton("Borrar") { _, _ ->
                        BaseDatos.obtener(activity).eliminarJugador(jugador.id)
                        if (JugadorActual.id(activity) == jugador.id) {
                            JugadorActual.cerrarSesion(activity)
                        }
                        alTerminar()
                    }
                    .setNegativeButton("Cancelar") { _, _ -> alTerminar() }
                    .setCancelable(false)
                    .show()
            }
            .setNegativeButton("Cancelar") { _, _ -> alTerminar() }
            .setCancelable(false)
            .show()
    }
}
