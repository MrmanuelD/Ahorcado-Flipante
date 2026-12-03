package com.example.ahorcado_flipante.modelo


/**
 * Banco de palabras del juego. 8 categorías con 6 palabras cada una = 48 niveles.
 *
 * La lista de abajo solo se usa para LLENAR la base de datos la primera vez
 * (ver BaseDatos.insertarDatosIniciales). Después, las palabras se leen de la tabla "palabras".
 * Si agregan o cambian palabras aquí, suban VERSION_BD en BaseDatos para que se recargue.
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

    internal val palabrasIniciales = mapOf(
        "Internet" to listOf("WIFI", "CORREO", "YOUTUBE", "DESCARGA", "SERVIDOR", "CONTRASEÑA"),
        "Cultura general" to listOf("MUSEO", "VOLCAN", "PLANETA", "ECLIPSE", "OXIGENO", "PIRAMIDE"),
        "Comida" to listOf("TACOS", "TAMAL", "POZOLE", "MACHACA", "CHILORIO", "AGUACHILE"),
        "Sistemas" to listOf("KOTLIN", "ANDROID", "FUNCION", "VARIABLE", "ALGORITMO", "COMPILADOR"),
        "Países" to listOf("JAPON", "MEXICO", "BRASIL", "CANADA", "ESPAÑA", "ARGENTINA"),
        "Memes" to listOf("VIRAL", "TROLL", "CRINGE", "LOMITO", "STICKER", "CHAVORRUCO"),
        "Famosos" to listOf("MESSI", "FRIDA", "CHABELO", "SHAKIRA", "EINSTEIN", "CANTINFLAS"),
        "Objetos" to listOf("LAMPARA", "CUCHARA", "MOCHILA", "TIJERAS", "PARAGUAS", "SOMBRERO")
    )
    /** Una pista por nivel, en el MISMO orden que palabrasIniciales. */
    private val pistas = mapOf(
        "Internet" to listOf(
            "Señal invisible que te conecta sin cables",
            "Mensajes que envías con un @",
            "Plataforma de videos con botón rojo",
            "Guardar un archivo de la red en tu celular",
            "Computadora que almacena y entrega páginas web",
            "Clave secreta para entrar a tu cuenta"
        ),
        "Cultura general" to listOf(
            "Lugar donde se exhiben obras y objetos históricos",
            "Montaña que puede lanzar lava",
            "La Tierra y Marte son ejemplos",
            "Cuando un astro tapa la luz de otro",
            "Gas que respiramos para vivir",
            "Construcción de Egipto con forma triangular"
        ),
        "Comida" to listOf(
            "Tortilla doblada con carne y salsa",
            "Masa envuelta en hoja de maíz y cocida al vapor",
            "Caldo de maíz con carne, típico de fiestas",
            "Carne seca deshebrada, típica del norte",
            "Carne de cerdo en salsa de chile, típica de Sinaloa",
            "Camarón con limón, chile y pepino, típico de Sinaloa"
        ),
        "Sistemas" to listOf(
            "Lenguaje con el que se programa esta app",
            "Sistema operativo de tu celular, con robot verde",
            "Bloque de código que se puede llamar varias veces",
            "Espacio con nombre que guarda un dato",
            "Serie de pasos para resolver un problema",
            "Programa que traduce el código a lenguaje de máquina"
        ),
        "Países" to listOf(
            "País del sol naciente",
            "Su bandera tiene un águila sobre un nopal",
            "País del carnaval y el Amazonas, habla portugués",
            "Su bandera tiene una hoja de maple",
            "País europeo, cuna del flamenco y la paella",
            "País sudamericano del tango y la Patagonia"
        ),
        "Memes" to listOf(
            "Algo que se comparte masivamente en redes",
            "Quien provoca en internet solo para molestar",
            "Algo que te da vergüenza ajena",
            "Forma cariñosa de llamar a un perrito",
            "Imagen pequeña que mandas en el chat",
            "Adulto que todavía se comporta como joven"
        ),
        "Famosos" to listOf(
            "Futbolista argentino con el número 10",
            "Pintora mexicana famosa por sus autorretratos",
            "Conductor mexicano, cumplía años cada domingo",
            "Cantante colombiana famosa por su baile",
            "Físico de la teoría de la relatividad",
            "Comediante mexicano del \"Ahí está el detalle\""
        ),
        "Objetos" to listOf(
            "Da luz en una habitación",
            "La usas para comer sopa",
            "La llevas en la espalda con tus cosas",
            "Sirven para cortar papel",
            "Te protege de la lluvia",
            "Prenda para la cabeza que cubre del sol"
        )
    )

    /** nivel va de 1 a 6. Si no hay pista regresa un texto genérico para que no truene. */
    fun obtenerPista(categoria: String, nivel: Int): String =
        pistas[categoria]?.getOrNull(nivel - 1) ?: "Categoría: $categoria"

    fun obtenerCategorias(): List<String> = BaseDatos.obtener().obtenerCategorias()

    /** nivel va de 1 a 6. Si algo viene mal regreso una palabra por defecto para que no truene. */
    fun obtenerPalabra(categoria: String, nivel: Int): String =
        BaseDatos.obtener().obtenerPalabra(categoria, nivel) ?: "AHORCADO"
}
