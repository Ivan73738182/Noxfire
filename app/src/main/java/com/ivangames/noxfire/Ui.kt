package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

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

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_UP) {
            for ((r, act) in taps) {
                if (r.contains(e.x, e.y)) {
                    act()
                    break
                }
            }
        }
        return true
    }
}
