package com.example.ahorcado_flipante.vista

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * Vista personalizada que dibuja la horca y el muñeco según los errores.
 * Orden de las partes: 1 cabeza (con sombrero), 2 cuerpo, 3 brazo izq,
 * 4 brazo der, 5 pierna izq, 6 pierna der.
 *
 * Todas las medidas son porcentajes del tamaño de la vista (por ejemplo 0.5f = la mitad),
 * así se ve igual en un celular chico o en uno grande.
 */
class AhorcadoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Mismos colores que usamos en las pantallas
    private val morado = Color.parseColor("#3A2D4D")
    private val moradoCuerpo = Color.parseColor("#7A6385")
    private val cafeCuerda = Color.parseColor("#C98A3A")
    private val piel = Color.parseColor("#FFE0B3")
    private val amarilloSombrero = Color.parseColor("#F2C45E")
    private val rojo = Color.parseColor("#D9583B")

    var errores = 0
        set(valor) {
            field = valor.coerceIn(0, 6)
            invalidate() // pide que se vuelva a dibujar
        }

    // Pinceles. Los creo una sola vez aquí y no dentro de onDraw porque onDraw se llama muchas veces
    private val pincelLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val pincelRelleno = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val camino = Path()
    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Uso un cuadrado centrado para que el dibujo no se estire
        val lado = min(width, height).toFloat()
        val inicioX = (width - lado) / 2f
        val inicioY = (height - lado) / 2f
        fun x(porcentaje: Float) = inicioX + lado * porcentaje
        fun y(porcentaje: Float) = inicioY + lado * porcentaje
        val grosor = lado * 0.035f

        // ---------- Horca ----------
        pincelLinea.color = morado
        pincelLinea.strokeWidth = grosor
        camino.reset()
        camino.moveTo(x(0.12f), y(0.95f)); camino.lineTo(x(0.48f), y(0.95f)) // base
        camino.moveTo(x(0.22f), y(0.95f)); camino.lineTo(x(0.22f), y(0.06f)) // poste
        camino.lineTo(x(0.68f), y(0.06f))                                      // viga de arriba
        camino.moveTo(x(0.22f), y(0.20f)); camino.lineTo(x(0.36f), y(0.06f)) // refuerzo en diagonal
        canvas.drawPath(camino, pincelLinea)

        // Cuerda
        pincelLinea.color = cafeCuerda
        pincelLinea.strokeWidth = grosor * 0.6f
        canvas.drawLine(x(0.68f), y(0.06f), x(0.68f), y(0.20f), pincelLinea)

        val centro = x(0.68f)
        val radioCabeza = lado * 0.09f
        val bordeDelgado = grosor * 0.55f

        // ---------- Cuerpo (parte 2) ----------
        // Lo dibujo antes que la cabeza para que la cabeza quede encima
        if (errores >= 2) {
            rect.set(centro - lado * 0.07f, y(0.38f), centro + lado * 0.07f, y(0.64f))
            pincelRelleno.color = moradoCuerpo
            canvas.drawRoundRect(rect, lado * 0.05f, lado * 0.05f, pincelRelleno)
            pincelLinea.color = morado
            pincelLinea.strokeWidth = bordeDelgado
            canvas.drawRoundRect(rect, lado * 0.05f, lado * 0.05f, pincelLinea)

            // Paliacate rojo en el cuello
            camino.reset()
            camino.moveTo(centro - lado * 0.05f, y(0.385f))
            camino.lineTo(centro + lado * 0.05f, y(0.385f))
            camino.lineTo(centro, y(0.44f))
            camino.close()
            pincelRelleno.color = rojo
            canvas.drawPath(camino, pincelRelleno)
        }

        // ---------- Brazos y piernas (partes 3 a 6) ----------
        pincelLinea.color = moradoCuerpo
        pincelLinea.strokeWidth = grosor * 1.1f
        if (errores >= 3) canvas.drawLine(centro - lado * 0.06f, y(0.42f), centro - lado * 0.17f, y(0.55f), pincelLinea)
        if (errores >= 4) canvas.drawLine(centro + lado * 0.06f, y(0.42f), centro + lado * 0.17f, y(0.55f), pincelLinea)
        if (errores >= 5) canvas.drawLine(centro - lado * 0.04f, y(0.63f), centro - lado * 0.11f, y(0.82f), pincelLinea)
        if (errores >= 6) canvas.drawLine(centro + lado * 0.04f, y(0.63f), centro + lado * 0.11f, y(0.82f), pincelLinea)

        // ---------- Cabeza con sombrero (parte 1) ----------
        if (errores >= 1) {
            dibujarCabeza(canvas, centro, y(0.29f), radioCabeza, bordeDelgado)
        }
    }

    private fun dibujarCabeza(canvas: Canvas, cx: Float, cy: Float, radio: Float, borde: Float) {
        // Cara
        pincelRelleno.color = piel
        canvas.drawCircle(cx, cy, radio, pincelRelleno)
        pincelLinea.color = morado
        pincelLinea.strokeWidth = borde
        canvas.drawCircle(cx, cy, radio, pincelLinea)

        // Copa del sombrero (la parte de arriba), hecha con dos curvas
        pincelRelleno.color = amarilloSombrero
        camino.reset()
        camino.moveTo(cx - radio * 0.85f, cy - radio * 0.55f)
        camino.quadTo(cx - radio * 0.9f, cy - radio * 1.75f, cx, cy - radio * 1.6f)
        camino.quadTo(cx + radio * 0.9f, cy - radio * 1.75f, cx + radio * 0.85f, cy - radio * 0.55f)
        camino.close()
        canvas.drawPath(camino, pincelRelleno)
        canvas.drawPath(camino, pincelLinea)

        // Ala ancha del sombrero (un óvalo aplastado)
        rect.set(cx - radio * 1.9f, cy - radio * 0.8f, cx + radio * 1.9f, cy - radio * 0.35f)
        canvas.drawOval(rect, pincelRelleno)
        canvas.drawOval(rect, pincelLinea)

        // Cuando ya perdió le pongo ojos de X
        if (errores >= 6) {
            val tam = radio * 0.18f
            val separacion = radio * 0.38f
            val ojoY = cy + radio * 0.15f
            for (ojoX in listOf(cx - separacion, cx + separacion)) {
                canvas.drawLine(ojoX - tam, ojoY - tam, ojoX + tam, ojoY + tam, pincelLinea)
                canvas.drawLine(ojoX - tam, ojoY + tam, ojoX + tam, ojoY - tam, pincelLinea)
            }
        }
    }
}
