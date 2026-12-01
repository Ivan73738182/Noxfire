package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Базовый экран: рисует себя на Canvas и срабатывает на нажатия по прямоугольникам. */
abstract class Screen(ctx: Context) : View(ctx) {
    protected val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val taps = ArrayList<Pair<RectF, () -> Unit>>()

    /** Единица размера: всё считается от высоты экрана в условных 720 пикселях. */
    protected val u: Float get() = height / 720f

    protected abstract fun drawScreen(c: Canvas)

    override fun onDraw(c: Canvas) {
        taps.clear()
        drawScreen(c)
    }

    protected fun box(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, col: Int, radius: Float = 0f) {
        paint.style = Paint.Style.FILL
        paint.color = col
        rect.set(x0, y0, x1, y1)
        c.drawRoundRect(rect, radius, radius, paint)
    }

    protected fun outline(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, col: Int, radius: Float, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width
        paint.color = col
        rect.set(x0, y0, x1, y1)
        c.drawRoundRect(rect, radius, radius, paint)
    }

    protected fun circle(c: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        paint.style = Paint.Style.FILL
        paint.color = col
        c.drawCircle(cx, cy, r, paint)
    }

    protected fun line(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, col: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width
        paint.color = col
        c.drawLine(x0, y0, x1, y1, paint)
    }

    protected fun label(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int,
                        center: Boolean = true, bold: Boolean = false) {
        paint.style = Paint.Style.FILL
        paint.color = col
        paint.textSize = size
        paint.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
        paint.isFakeBoldText = bold
        c.drawText(s, x, y, paint)
    }

    /** Кнопка с подписью: onTap срабатывает, если палец отпущен внутри. */
    protected fun button(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, text: String,
                         fill: Int, textCol: Int, size: Float, onTap: () -> Unit) {
        box(c, x0, y0, x1, y1, fill, (y1 - y0) * 0.2f)
        label(c, text, (x0 + x1) / 2f, (y0 + y1) / 2f + size * 0.35f, size, textCol, true, true)
        taps.add(RectF(x0, y0, x1, y1) to onTap)
    }

    /** Невидимая область нажатия. */
    protected fun tap(x0: Float, y0: Float, x1: Float, y1: Float, onTap: () -> Unit) {
        taps.add(RectF(x0, y0, x1, y1) to onTap)
    }

    /** Значок «Играть»: треугольник, острием вправо, рисуется полосками. */
    protected fun iconPlay(c: Canvas, cx: Float, cy: Float, s: Float, col: Int) {
        val x0 = cx - s / 2f
        var x = 0f
        while (x <= s) {
            val hh = (s / 2f) * (1f - x / s)
            box(c, x0 + x, cy - hh, x0 + x + 2 * u, cy + hh, col)
            x += 2 * u
        }
    }

    /** Значок шестерёнки: восемь зубцов и отверстие цвета фона. */
    protected fun iconGear(c: Canvas, cx: Float, cy: Float, r: Float, col: Int, bg: Int) {
        for (k in 0 until 8) {
            val a = k * 0.7853982f
            circle(c, cx + cos(a) * r * 0.8f, cy + sin(a) * r * 0.8f, r * 0.28f, col)
        }
        circle(c, cx, cy, r * 0.72f, col)
        circle(c, cx, cy, r * 0.3f, bg)
    }

    /** Значок тележки: корзина, ручка и два колеса. */
    protected fun iconCart(c: Canvas, cx: Float, cy: Float, s: Float, col: Int) {
        val x0 = cx - s * 0.4f
        val x1 = cx + s * 0.45f
        val top = cy - s * 0.3f
        val bot = cy + s * 0.12f
        line(c, x0 - s * 0.4f, top - s * 0.2f, x0 - s * 0.1f, top - s * 0.2f, col, 5 * u)
        line(c, x0 - s * 0.1f, top - s * 0.2f, x0 + s * 0.05f, bot + s * 0.12f, col, 5 * u)
        box(c, x0, top, x1, bot, col, 4 * u)
        circle(c, x0 + s * 0.12f, bot + s * 0.3f, s * 0.1f, col)
        circle(c, x1 - s * 0.12f, bot + s * 0.3f, s * 0.1f, col)
    }

    /** Есть ли кнопка в точке (x, y). */
    protected fun isOnTap(x: Float, y: Float): Boolean = taps.any { it.first.contains(x, y) }

    /** Запускает действие кнопки в точке (x, y), если она там есть. */
    protected fun tapAt(x: Float, y: Float) {
        for ((r, act) in taps) {
            if (r.contains(x, y)) {
                act()
                break
            }
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_UP) tapAt(e.x, e.y)
        return true
    }
}
