package com.example.ahorcado_flipante.controlador

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ahorcado_flipante.R
import com.example.ahorcado_flipante.modelo.BancoPalabras
import com.example.ahorcado_flipante.modelo.BaseDatos
import com.example.ahorcado_flipante.modelo.JugadorActual
import com.example.ahorcado_flipante.modelo.Partida
import com.example.ahorcado_flipante.modelo.ProgresoNiveles
import com.example.ahorcado_flipante.utilidades.GestorAudio
import com.example.ahorcado_flipante.utilidades.dp
import com.example.ahorcado_flipante.utilidades.respetarBarrasDelSistema
import com.example.ahorcado_flipante.vista.AhorcadoView

/**
 * Pantalla donde se juega un nivel (CU4 Jugar nivel y CU5 Seleccionar letra).
 * Recibe la categoría y el número de nivel desde PantallaNiveles.
 */
class PantallaJuego : AppCompatActivity() {

    companion object {
        const val EXTRA_CATEGORIA = "categoria"
        const val EXTRA_NIVEL = "nivel"

        // Filas del teclado. Es QWERTY pero con la Ñ porque el juego es en español
        private val FILAS_TECLADO = listOf("QWERTYUIOP", "ASDFGHJKLÑ", "ZXCVBNM")
    }

    private val partida = Partida()
    private lateinit var categoria: String
    private var nivel = 1

    private lateinit var vistaAhorcado: AhorcadoView
    private lateinit var tvPalabra: TextView
    private lateinit var tvFallos: TextView
    private lateinit var tvNivel: TextView
    private lateinit var tvPista: TextView
    private lateinit var contenedorTeclado: LinearLayout

    // Guardo cada tecla con su letra para poder desactivarla después
    private val teclas = mutableMapOf<Char, TextView>()

    // Para esperar un poquito antes de mostrar el resultado
    private val handler = Handler(Looper.getMainLooper())
    private var dialogoResultado: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_juego)
        respetarBarrasDelSistema()

        categoria = intent.getStringExtra(EXTRA_CATEGORIA) ?: "Memes"
        nivel = intent.getIntExtra(EXTRA_NIVEL, 1)

        vistaAhorcado = findViewById(R.id.vistaAhorcado)
        tvPalabra = findViewById(R.id.tvPalabra)
        tvFallos = findViewById(R.id.tvFallos)
        tvNivel = findViewById(R.id.tvNivel)
        tvPista = findViewById(R.id.tvPista)
        contenedorTeclado = findViewById(R.id.contenedorTeclado)

        findViewById<TextView>(R.id.tvTitulo).text = categoria
        // Si sale a mitad del nivel, el intento no cuenta (CU7)
        findViewById<View>(R.id.btnAtras).setOnClickListener { finish() }

        crearTeclado()
        cargarNivel(nivel)
    }

    private fun cargarNivel(numero: Int) {
        nivel = numero
        tvNivel.text = if (categoria == BancoPalabras.CATEGORIA_SECRETA) "Nivel secreto ⭐" else "Nivel $nivel"
        tvPista.text = "💡 ${BancoPalabras.obtenerPista(categoria, nivel)}"
        partida.iniciarPartida(BancoPalabras.obtenerPalabra(categoria, nivel))

        // Dejo todas las teclas como nuevas
        for (tecla in teclas.values) {
            tecla.isEnabled = true
            tecla.setBackgroundResource(R.drawable.bg_boton_categoria)
            tecla.setTextColor(Color.WHITE)
        }
        tvPalabra.setTextColor(Color.parseColor("#3A2D4D"))
        actualizarPantalla()
    }

    /** Crea las teclas en código para no escribir 27 TextView en el XML. */
    private fun crearTeclado() {
        contenedorTeclado.removeAllViews()

        for (fila in FILAS_TECLADO) {
            val filaVista = LinearLayout(this)
            filaVista.orientation = LinearLayout.HORIZONTAL
            filaVista.gravity = Gravity.CENTER
            // weightSum en 10 para que en la fila de 7 letras las teclas
            // tengan el mismo tamaño que en las filas de 10
            filaVista.weightSum = 10f

            for (letra in fila) {
                val tecla = TextView(this)
                tecla.text = letra.toString()
                tecla.gravity = Gravity.CENTER
                tecla.textSize = 15f
                tecla.setTypeface(tecla.typeface, android.graphics.Typeface.BOLD)
                tecla.setTextColor(Color.WHITE)
                // Reutilizo el mismo fondo de los botones de categoría (rojo con sombra morada)
                tecla.setBackgroundResource(R.drawable.bg_boton_categoria)
                tecla.setPadding(0, 0, 0, dp(4))
                tecla.setOnClickListener { presionarLetra(letra) }

                val params = LinearLayout.LayoutParams(0, dp(44), 1f)
                params.setMargins(dp(2), dp(3), dp(2), dp(3))
                filaVista.addView(tecla, params)

                teclas[letra] = tecla
            }
            contenedorTeclado.addView(filaVista)
        }
    }

    private fun presionarLetra(letra: Char) {
        val resultado = partida.evaluarLetra(letra)
        if (resultado == Partida.ResultadoLetra.REPETIDA) return

        // La tecla se desactiva y cambia de color según si acertó o no
        val tecla = teclas[letra] ?: return
        tecla.isEnabled = false
        if (resultado == Partida.ResultadoLetra.ACIERTO) {
            tecla.setBackgroundResource(R.drawable.bg_tecla_acierto)
        } else {
            tecla.setBackgroundResource(R.drawable.bg_nivel_bloqueado)
            tecla.setTextColor(getColor(R.color.nivel_bloqueado_texto))
        }

        // Sonido según si acertó o falló
        if (resultado == Partida.ResultadoLetra.ACIERTO) {
            GestorAudio.efectoCorrecto(this)
        } else {
            GestorAudio.efectoIncorrecto(this)
        }

        actualizarPantalla()

        if (partida.verificarResultado() != Partida.Estado.EN_CURSO) {
            // Bloqueo todo el teclado y espero un poco para que se vea la última jugada
            for (t in teclas.values) t.isEnabled = false
            handler.postDelayed({ terminarPartida() }, 700)
        }
    }

    private fun actualizarPantalla() {
        tvPalabra.text = partida.palabraOculta()
        tvFallos.text = "${partida.errores} de ${partida.maxErrores} fallos"
        vistaAhorcado.errores = partida.errores

        // Cuando le queda un solo intento, el contador se pone rojo
        if (partida.errores >= partida.maxErrores - 1) {
            tvFallos.setTextColor(Color.parseColor("#D9583B"))
        } else {
            tvFallos.setTextColor(Color.parseColor("#7A6A55"))
        }
    }

    /** CU6: guarda el progreso y muestra la ventana de resultado. */
    private fun terminarPartida() {
        if (isFinishing) return

        val gano = partida.verificarResultado() == Partida.Estado.GANADA
        val estrellas = partida.calcularEstrellas()

        // Guardo la partida en el historial del jugador actual (tabla "partidas")
        val jugador = JugadorActual.id(this)
        if (jugador != JugadorActual.NINGUNO) {
            BaseDatos.obtener(this).registrarPartida(
                jugador, categoria, nivel, partida.palabra, gano, partida.errores, estrellas
            )
        }

        if (gano) {
            // Esto es lo que desbloquea el siguiente nivel en PantallaNiveles
            ProgresoNiveles.marcarCompletado(this, categoria, nivel, estrellas)
            GestorAudio.efectoGanar(this)
        } else {
            GestorAudio.efectoPerder(this)
            // Si perdió le enseño la palabra completa en rojo
            tvPalabra.text = partida.palabra.toList().joinToString(" ")
            tvPalabra.setTextColor(Color.parseColor("#D9583B"))
        }

        mostrarResultado(gano, estrellas)
    }

    private fun mostrarResultado(gano: Boolean, estrellas: Int) {
        val dialogo = Dialog(this)
        dialogo.requestWindowFeature(Window.FEATURE_NO_TITLE) // sin barra de título arriba
        dialogo.setContentView(R.layout.dialogo_resultado)
        dialogo.setCancelable(false) // que no se cierre tocando afuera
        // El fondo de la ventana lo hago transparente para que se vea la tarjeta redondeada
        dialogo.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvMensaje = dialogo.findViewById<TextView>(R.id.tvMensaje)
        val tvEstrellas = dialogo.findViewById<TextView>(R.id.tvEstrellas)
        val tvDetalle = dialogo.findViewById<TextView>(R.id.tvDetalle)
        val btnAccion = dialogo.findViewById<TextView>(R.id.btnAccion)
        val btnVerNiveles = dialogo.findViewById<TextView>(R.id.btnVerNiveles)
        val btnCerrar = dialogo.findViewById<View>(R.id.btnCerrar)

        // Estrellas llenas y vacías, igual que en los botones de nivel
        tvEstrellas.text = "★".repeat(estrellas) + "☆".repeat(3 - estrellas)

        val esUltimoNivel = nivel >= PantallaNiveles.TOTAL_NIVELES

        if (gano) {
            tvMensaje.text = "Nivel\nsuperado"
            if (esUltimoNivel) {
                tvDetalle.text = if (categoria == BancoPalabras.CATEGORIA_SECRETA) {
                    "¡Completaste el nivel secreto!"
                } else {
                    "¡Completaste la categoría!"
                }
                tvDetalle.visibility = View.VISIBLE
                btnAccion.text = "Ver niveles"
                btnAccion.setOnClickListener { dialogo.dismiss(); finish() }
                btnVerNiveles.visibility = View.GONE
            } else {
                btnAccion.text = "Siguiente"
                btnAccion.setOnClickListener {
                    dialogo.dismiss()
                    cargarNivel(nivel + 1)
                }
            }
        } else {
            tvMensaje.text = "Nivel\nfallido"
            tvDetalle.text = "La palabra era: ${partida.palabra}"
            tvDetalle.visibility = View.VISIBLE
            btnAccion.text = "Reintentar"
            btnAccion.setOnClickListener {
                dialogo.dismiss()
                cargarNivel(nivel)
            }
        }

        // La X y "Ver niveles" regresan a la pantalla de niveles
        btnCerrar.setOnClickListener { dialogo.dismiss(); finish() }
        btnVerNiveles.setOnClickListener { dialogo.dismiss(); finish() }

        dialogoResultado = dialogo
        dialogo.show()
        // Que la ventana use todo el ancho; los márgenes los pone el XML
        dialogo.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onDestroy() {
        // Limpio para que no se quede el diálogo o el handler pendiente al salir
        handler.removeCallbacksAndMessages(null)
        dialogoResultado?.dismiss()
        super.onDestroy()
    }
}