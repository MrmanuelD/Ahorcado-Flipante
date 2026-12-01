package com.example.ahorcado_flipante.modelo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base de datos SQLite del juego (archivo "ahorcado.db" dentro del celular).
 *
 * Tablas:
 *  - jugadores:  los nombres de las personas que juegan en este celular
 *  - categorias: las 8 categorías del juego
 *  - palabras:   una palabra por cada nivel de cada categoría
 *  - progreso:   estrellas de CADA JUGADOR en cada nivel (0 = no completado)
 *  - partidas:   historial de todas las partidas terminadas de cada jugador
 *
 * Diagrama (relaciones):
 *   jugadores  1 ──< progreso >── 1 categorias
 *   jugadores  1 ──< partidas >── 1 categorias
 *   categorias 1 ──< palabras
 *
 * Si se borra un jugador, se borran solos su progreso y sus partidas (ON DELETE CASCADE).
 *
 * Uso SQLiteOpenHelper porque ya viene incluido en Android (no hay que agregar librerías).
 * Se crea UNA sola vez en AhorcadoApp con BaseDatos.iniciar(this) y luego
 * desde cualquier lado se usa BaseDatos.obtener().
 */
class BaseDatos private constructor(private val contexto: Context) :
    SQLiteOpenHelper(contexto, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "ahorcado.db"

        // Versión 1: categorías, palabras, progreso y partidas
        // Versión 2: se agregó la tabla jugadores (progreso y partidas por jugador)
        // Si cambian las tablas o las palabras del BancoPalabras, suban este número
        // y agreguen el cambio en onUpgrade
        private const val VERSION_BD = 2

        // Nombres de tablas
        private const val T_JUGADORES = "jugadores"
        private const val T_CATEGORIAS = "categorias"
        private const val T_PALABRAS = "palabras"
        private const val T_PROGRESO = "progreso"
        private const val T_PARTIDAS = "partidas"

        // Nombre que se le pone al jugador cuando hay progreso de antes de que existieran jugadores
        private const val JUGADOR_POR_DEFECTO = "Jugador 1"

        @Volatile
        private var instancia: BaseDatos? = null

        /** Se llama una vez al abrir la app (en AhorcadoApp.onCreate). */
        fun iniciar(context: Context) {
            if (instancia == null) {
                synchronized(this) {
                    if (instancia == null) instancia = BaseDatos(context.applicationContext)
                }
            }
        }

        fun obtener(): BaseDatos =
            instancia ?: error("Falta llamar BaseDatos.iniciar() en AhorcadoApp")

        fun obtener(context: Context): BaseDatos {
            iniciar(context)
            return obtener()
        }
    }

    /** Un renglón de la tabla jugadores, con sus estrellas totales para mostrarlas en la lista. */
    data class Jugador(val id: Long, val nombre: String, val estrellas: Int = 0)

    /** Resumen para una pantalla de estadísticas. */
    data class Estadisticas(
        val jugadas: Int,
        val ganadas: Int,
        val perdidas: Int,
        val estrellasTotales: Int
    )

    // ======================================================================
    //  Creación y actualización de la base
    // ======================================================================

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // SQLite trae las llaves foráneas apagadas, aquí las prendo
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        crearTablaJugadores(db)
        db.execSQL(
            """
            CREATE TABLE $T_CATEGORIAS (
                id     INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL UNIQUE
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE $T_PALABRAS (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                categoria_id INTEGER NOT NULL REFERENCES $T_CATEGORIAS(id) ON DELETE CASCADE,
                nivel        INTEGER NOT NULL,
                palabra      TEXT NOT NULL,
                UNIQUE (categoria_id, nivel)
            )
            """
        )
        crearTablaProgreso(db)
        crearTablaPartidas(db)

        insertarDatosIniciales(db)
        migrarProgresoDeSharedPreferences(db)
    }

    /**
     * Se ejecuta cuando el celular tiene una versión vieja de la base.
     * En lugar de borrar todo, paso los datos a las tablas nuevas para no perder el progreso.
     */
    override fun onUpgrade(db: SQLiteDatabase, versionVieja: Int, versionNueva: Int) {
        if (versionVieja < 2) {
            // Antes no había jugadores: todo el progreso existente se le asigna a "Jugador 1"
            crearTablaJugadores(db)

            val habiaDatos = contar(db, T_PROGRESO) > 0 || contar(db, T_PARTIDAS) > 0
            val jugadorId = if (habiaDatos) insertarJugador(db, JUGADOR_POR_DEFECTO) else -1L

            // SQLite no deja agregar una llave primaria a una tabla que ya existe,
            // así que renombro la vieja, creo la nueva y copio los datos
            db.execSQL("ALTER TABLE $T_PROGRESO RENAME TO progreso_v1")
            db.execSQL("ALTER TABLE $T_PARTIDAS RENAME TO partidas_v1")
            crearTablaProgreso(db)
            crearTablaPartidas(db)

            if (habiaDatos) {
                db.execSQL(
                    """
                    INSERT INTO $T_PROGRESO (jugador_id, categoria_id, nivel, estrellas)
                    SELECT $jugadorId, categoria_id, nivel, estrellas FROM progreso_v1
                    """
                )
                db.execSQL(
                    """
                    INSERT INTO $T_PARTIDAS
                        (jugador_id, categoria_id, nivel, palabra, gano, errores, estrellas, fecha)
                    SELECT $jugadorId, categoria_id, nivel, palabra, gano, errores, estrellas, fecha
                    FROM partidas_v1
                    """
                )
                JugadorActual.cambiar(contexto, jugadorId)
            }

            db.execSQL("DROP TABLE progreso_v1")
            db.execSQL("DROP TABLE partidas_v1")
        }
    }

    private fun crearTablaJugadores(db: SQLiteDatabase) {
        // COLLATE NOCASE: "Ana" y "ana" cuentan como el mismo nombre
        db.execSQL(
            """
            CREATE TABLE $T_JUGADORES (
                id     INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL UNIQUE COLLATE NOCASE,
                creado INTEGER NOT NULL
            )
            """
        )
    }

    private fun crearTablaProgreso(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_PROGRESO (
                jugador_id   INTEGER NOT NULL REFERENCES $T_JUGADORES(id) ON DELETE CASCADE,
                categoria_id INTEGER NOT NULL REFERENCES $T_CATEGORIAS(id) ON DELETE CASCADE,
                nivel        INTEGER NOT NULL,
                estrellas    INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY (jugador_id, categoria_id, nivel)
            )
            """
        )
    }

    private fun crearTablaPartidas(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_PARTIDAS (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                jugador_id   INTEGER NOT NULL REFERENCES $T_JUGADORES(id) ON DELETE CASCADE,
                categoria_id INTEGER NOT NULL REFERENCES $T_CATEGORIAS(id) ON DELETE CASCADE,
                nivel        INTEGER NOT NULL,
                palabra      TEXT NOT NULL,
                gano         INTEGER NOT NULL,
                errores      INTEGER NOT NULL,
                estrellas    INTEGER NOT NULL,
                fecha        INTEGER NOT NULL
            )
            """
        )
    }

    /** Llena las tablas categorias y palabras con lo que está en BancoPalabras. */
    private fun insertarDatosIniciales(db: SQLiteDatabase) {
        for ((categoria, lista) in BancoPalabras.palabrasIniciales) {
            val valoresCategoria = ContentValues().apply { put("nombre", categoria) }
            val categoriaId = db.insert(T_CATEGORIAS, null, valoresCategoria)

            lista.forEachIndexed { indice, palabra ->
                val valores = ContentValues().apply {
                    put("categoria_id", categoriaId)
                    put("nivel", indice + 1)
                    put("palabra", palabra)
                }
                db.insert(T_PALABRAS, null, valores)
            }
        }
    }

    /**
     * Antes de la base de datos, el progreso se guardaba en SharedPreferences.
     * Si el jugador ya tenía estrellas, se las paso a "Jugador 1" para que no pierda nada.
     */
    private fun migrarProgresoDeSharedPreferences(db: SQLiteDatabase) {
        val prefs = contexto.getSharedPreferences("progreso_niveles", Context.MODE_PRIVATE)
        if (prefs.all.isEmpty()) return

        val jugadorId = insertarJugador(db, JUGADOR_POR_DEFECTO)
        for ((categoria, lista) in BancoPalabras.palabrasIniciales) {
            val categoriaId = idCategoria(db, categoria) ?: continue
            for (nivel in 1..lista.size) {
                val clave = "${categoria.lowercase()}_nivel_${nivel}_estrellas"
                val estrellas = prefs.getInt(clave, 0)
                if (estrellas > 0) {
                    val valores = ContentValues().apply {
                        put("jugador_id", jugadorId)
                        put("categoria_id", categoriaId)
                        put("nivel", nivel)
                        put("estrellas", estrellas)
                    }
                    db.insertWithOnConflict(T_PROGRESO, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
        }
        prefs.edit().clear().apply()
        JugadorActual.cambiar(contexto, jugadorId)
    }

    private fun contar(db: SQLiteDatabase, tabla: String): Int {
        db.rawQuery("SELECT COUNT(*) FROM $tabla", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun idCategoria(db: SQLiteDatabase, nombre: String): Long? {
        db.rawQuery("SELECT id FROM $T_CATEGORIAS WHERE nombre = ?", arrayOf(nombre)).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else null
        }
    }

    // ======================================================================
    //  Jugadores
    // ======================================================================

    private fun insertarJugador(db: SQLiteDatabase, nombre: String): Long {
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("creado", System.currentTimeMillis())
        }
        // Regresa -1 si el nombre ya existe (por el UNIQUE)
        return db.insertWithOnConflict(T_JUGADORES, null, valores, SQLiteDatabase.CONFLICT_IGNORE)
    }

    /** Crea un jugador nuevo. Regresa su id, o -1 si ya existe alguien con ese nombre. */
    fun agregarJugador(nombre: String): Long {
        if (existeNombre(nombre)) return -1
        return insertarJugador(writableDatabase, nombre.trim())
    }

    fun existeNombre(nombre: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $T_JUGADORES WHERE nombre = ?", arrayOf(nombre.trim())
        ).use { c -> return c.moveToFirst() }
    }

    /** Todos los jugadores con sus estrellas totales, ordenados por nombre. */
    fun obtenerJugadores(): List<Jugador> {
        val sql = """
            SELECT j.id, j.nombre, COALESCE(SUM(p.estrellas), 0)
            FROM $T_JUGADORES j
            LEFT JOIN $T_PROGRESO p ON p.jugador_id = j.id
            GROUP BY j.id
            ORDER BY j.nombre COLLATE NOCASE
        """
        val lista = mutableListOf<Jugador>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) lista.add(Jugador(c.getLong(0), c.getString(1), c.getInt(2)))
        }
        return lista
    }

    fun obtenerJugador(id: Long): Jugador? {
        readableDatabase.rawQuery(
            "SELECT id, nombre FROM $T_JUGADORES WHERE id = ?", arrayOf(id.toString())
        ).use { c ->
            return if (c.moveToFirst()) Jugador(c.getLong(0), c.getString(1)) else null
        }
    }

    /** Borra al jugador y, por el ON DELETE CASCADE, también su progreso y sus partidas. */
    fun eliminarJugador(id: Long) {
        writableDatabase.delete(T_JUGADORES, "id = ?", arrayOf(id.toString()))
    }

    // ======================================================================
    //  Categorías y palabras
    // ======================================================================

    fun obtenerCategorias(): List<String> {
        val lista = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT nombre FROM $T_CATEGORIAS ORDER BY id", null).use { c ->
            while (c.moveToNext()) lista.add(c.getString(0))
        }
        return lista
    }

    /** Regresa la palabra del nivel, o null si no existe. */
    fun obtenerPalabra(categoria: String, nivel: Int): String? {
        val sql = """
            SELECT p.palabra
            FROM $T_PALABRAS p
            JOIN $T_CATEGORIAS c ON c.id = p.categoria_id
            WHERE c.nombre = ? AND p.nivel = ?
        """
        readableDatabase.rawQuery(sql, arrayOf(categoria, nivel.toString())).use { c ->
            return if (c.moveToFirst()) c.getString(0) else null
        }
    }

    fun totalNiveles(categoria: String): Int {
        val sql = """
            SELECT COUNT(*) FROM $T_PALABRAS p
            JOIN $T_CATEGORIAS c ON c.id = p.categoria_id
            WHERE c.nombre = ?
        """
        readableDatabase.rawQuery(sql, arrayOf(categoria)).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    // ======================================================================
    //  Progreso (estrellas por jugador y nivel)
    // ======================================================================

    fun obtenerEstrellas(jugadorId: Long, categoria: String, nivel: Int): Int {
        val sql = """
            SELECT pr.estrellas
            FROM $T_PROGRESO pr
            JOIN $T_CATEGORIAS c ON c.id = pr.categoria_id
            WHERE pr.jugador_id = ? AND c.nombre = ? AND pr.nivel = ?
        """
        readableDatabase.rawQuery(
            sql, arrayOf(jugadorId.toString(), categoria, nivel.toString())
        ).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    /** Guarda las estrellas solo si son más que las que ya tenía (conserva la mejor). */
    fun guardarEstrellas(jugadorId: Long, categoria: String, nivel: Int, estrellas: Int) {
        val db = writableDatabase
        val categoriaId = idCategoria(db, categoria) ?: return
        if (estrellas <= obtenerEstrellas(jugadorId, categoria, nivel)) return

        val valores = ContentValues().apply {
            put("jugador_id", jugadorId)
            put("categoria_id", categoriaId)
            put("nivel", nivel)
            put("estrellas", estrellas)
        }
        db.insertWithOnConflict(T_PROGRESO, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    /** Borra el progreso y el historial de UN jugador (el jugador se queda). */
    fun reiniciarProgreso(jugadorId: Long) {
        val db = writableDatabase
        val args = arrayOf(jugadorId.toString())
        db.delete(T_PROGRESO, "jugador_id = ?", args)
        db.delete(T_PARTIDAS, "jugador_id = ?", args)
    }

    // ======================================================================
    //  Historial de partidas
    // ======================================================================

    fun registrarPartida(
        jugadorId: Long,
        categoria: String,
        nivel: Int,
        palabra: String,
        gano: Boolean,
        errores: Int,
        estrellas: Int
    ) {
        val db = writableDatabase
        val categoriaId = idCategoria(db, categoria) ?: return
        val valores = ContentValues().apply {
            put("jugador_id", jugadorId)
            put("categoria_id", categoriaId)
            put("nivel", nivel)
            put("palabra", palabra)
            put("gano", if (gano) 1 else 0)
            put("errores", errores)
            put("estrellas", estrellas)
            put("fecha", System.currentTimeMillis())
        }
        db.insert(T_PARTIDAS, null, valores)
    }

    fun obtenerEstadisticas(jugadorId: Long): Estadisticas {
        val args = arrayOf(jugadorId.toString())
        var jugadas = 0
        var ganadas = 0
        readableDatabase.rawQuery(
            "SELECT COUNT(*), COALESCE(SUM(gano), 0) FROM $T_PARTIDAS WHERE jugador_id = ?", args
        ).use { c ->
            if (c.moveToFirst()) {
                jugadas = c.getInt(0)
                ganadas = c.getInt(1)
            }
        }
        var estrellas = 0
        readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(estrellas), 0) FROM $T_PROGRESO WHERE jugador_id = ?", args
        ).use { c ->
            if (c.moveToFirst()) estrellas = c.getInt(0)
        }
        return Estadisticas(jugadas, ganadas, jugadas - ganadas, estrellas)
    }
}
