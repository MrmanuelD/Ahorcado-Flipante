package com.example.ahorcado_flipante.modelo

/**
 * Lógica de una partida del ahorcado (clase Partida del diagrama de clases).
 * No usa nada de Android, solo guarda la palabra, las letras usadas y los errores.
 */
class Partida {

    // Lo que puede pasar al tocar una letra
    enum class ResultadoLetra { ACIERTO, ERROR, REPETIDA }

    // En qué va la partida
    enum class Estado { EN_CURSO, GANADA, PERDIDA }

    var palabra: String = ""
        private set
    private val letrasUsadas = mutableListOf<Char>()
    var errores: Int = 0
        private set

    // 6 errores = cabeza, cuerpo, 2 brazos y 2 piernas
    val maxErrores: Int = 6

    fun iniciarPartida(palabraNueva: String) {
        palabra = palabraNueva.uppercase()
        letrasUsadas.clear()
        errores = 0
    }

    fun evaluarLetra(letra: Char): ResultadoLetra {
        val l = letra.uppercaseChar()

        // Si ya terminó o la letra ya se usó, no cuenta (caso E1 del CU5)
        if (verificarResultado() != Estado.EN_CURSO || l in letrasUsadas) {
            return ResultadoLetra.REPETIDA
        }

        letrasUsadas.add(l)
        return if (l in palabra) {
            ResultadoLetra.ACIERTO
        } else {
            errores++
            ResultadoLetra.ERROR
        }
    }

    fun verificarResultado(): Estado {
        if (errores >= maxErrores) return Estado.PERDIDA

        // Gana cuando todas las letras de la palabra ya fueron elegidas
        val completa = palabra.isNotEmpty() && palabra.all { it in letrasUsadas }
        return if (completa) Estado.GANADA else Estado.EN_CURSO
    }

    /**
     * Regla de estrellas que decidimos (en el CU6 estaba pendiente):
     * 0 o 1 error = 3 estrellas, 2 o 3 errores = 2, 4 o 5 errores = 1.
     */
    fun calcularEstrellas(): Int {
        if (verificarResultado() != Estado.GANADA) return 0
        return when {
            errores <= 1 -> 3
            errores <= 3 -> 2
            else -> 1
        }
    }

    /** Regresa la palabra como se ve en pantalla, por ejemplo "T _ C _ S". */
    fun palabraOculta(): String =
        palabra.map { if (it in letrasUsadas) it else '_' }.joinToString(" ")

    fun obtenerLetrasUsadas(): List<Char> = letrasUsadas.toList()
}
