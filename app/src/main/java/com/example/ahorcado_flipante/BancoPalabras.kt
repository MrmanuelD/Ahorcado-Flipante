package com.example.ahorcado_flipante

/**
 * Banco de palabras guardado en la app, así el juego funciona sin internet.
 * 8 categorías con 6 palabras cada una = 48 niveles.
 *
 * Reglas para agregar palabras:
 *  - En MAYÚSCULAS y sin acentos (el teclado no tiene Á, É, etc.)
 *  - La Ñ sí se puede porque está en el teclado
 *  - Una palabra por nivel, de la más fácil (corta) a la más difícil (larga)
 *
 * Los nombres tienen que ser iguales a los textos de los botones en pantallacategorias.xml,
 * porque PantallaNiveles guarda el progreso usando el nombre de la categoría.
 */
object BancoPalabras {

    private val palabras = mapOf(
        "Internet" to listOf("WIFI", "CORREO", "YOUTUBE", "DESCARGA", "SERVIDOR", "CONTRASEÑA"),
        "Cultura general" to listOf("MUSEO", "VOLCAN", "PLANETA", "ECLIPSE", "OXIGENO", "PIRAMIDE"),
        "Comida" to listOf("TACOS", "TAMAL", "POZOLE", "MACHACA", "CHILORIO", "AGUACHILE"),
        "Sistemas" to listOf("KOTLIN", "ANDROID", "FUNCION", "VARIABLE", "ALGORITMO", "COMPILADOR"),
        "Países" to listOf("JAPON", "MEXICO", "BRASIL", "CANADA", "ESPAÑA", "ARGENTINA"),
        "Memes" to listOf("VIRAL", "TROLL", "CRINGE", "LOMITO", "STICKER", "CHAVORRUCO"),
        "Famosos" to listOf("MESSI", "FRIDA", "CHABELO", "SHAKIRA", "EINSTEIN", "CANTINFLAS"),
        "Objetos" to listOf("LAMPARA", "CUCHARA", "MOCHILA", "TIJERAS", "PARAGUAS", "SOMBRERO")
    )

    fun obtenerCategorias(): List<String> = palabras.keys.toList()

    /** nivel va de 1 a 6. Si algo viene mal regreso una palabra por defecto para que no truene. */
    fun obtenerPalabra(categoria: String, nivel: Int): String {
        val lista = palabras[categoria] ?: return "AHORCADO"
        return lista.getOrElse(nivel - 1) { lista.last() }
    }
}
