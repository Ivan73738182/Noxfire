package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.os.SystemClock

/**
 * Главное меню. Слева: «Играть», магазин, настройки (значки нарисованы кодом).
 * «Играть» без режима открывает выбор режима. С режимом запускает отсчёт 5 секунд
 * на самой кнопке, потом переход к загрузке. Повторное нажатие отменяет отсчёт.
 */
class MenuScreen(
    ctx: Context,
    private var mode: Mode?,
    private val onModes: () -> Unit,
    private val onShop: () -> Unit,
    private val onSettings: () -> Unit,
    private val onStart: (Mode) -> Unit,
) : Screen(ctx) {
    private var countStart = -1L
    private val countSeconds = 5

    private val accent = 0xFFFF8A3D.toInt()
    private val white = 0xFFFFFFFF.toInt()
    private val grey = 0xFFA9B8D6.toInt()
    private val panel = 0xFF1B2538.toInt()
    private val tileOn = 0xFF2A3A5C.toInt()
    private val tileOff = 0xFF1A2438.toInt()
    private val green = 0xFF3AAA4A.toInt()
    private val greenDark = 0xFF1E6B2C.toInt()
    private val orangeDark = 0xFF9A4A1A.toInt()

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()

        // фон: тёмный, внизу полоса, над ней тонкая линия-акцент
        box(c, 0f, 0f, w, h, 0xFF0D131D.toInt())
        box(c, 0f, h * 0.78f, w, h, 0xFF121B2A.toInt())
        box(c, 0f, h * 0.78f, w, h * 0.78f + 3 * u, accent)

        drawSideTiles(c, w, h)
        drawTopBar(c, w, h)
        drawTitle(c, w, h)
        drawPlay(c, w, h)
    }

    private fun drawSideTiles(c: Canvas, w: Float, h: Float) {
        val x0 = w * 0.02f
        val x1 = w * 0.085f
        // «Играть» (активная вкладка)
        box(c, x0, h * 0.04f, x1, h * 0.17f, tileOn, 14 * u)
        iconPlay(c, (x0 + x1) / 2f + 2 * u, h * 0.105f, h * 0.06f, white)
        tap(x0, h * 0.04f, x1, h * 0.17f) { }
        // магазин
        box(c, x0, h * 0.36f, x1, h * 0.49f, tileOff, 14 * u)
        iconCart(c, (x0 + x1) / 2f, h * 0.425f, h * 0.075f, grey)
        tap(x0, h * 0.36f, x1, h * 0.49f) { onShop() }
        // настройки
        box(c, x0, h * 0.56f, x1, h * 0.69f, tileOff, 14 * u)
        iconGear(c, (x0 + x1) / 2f, h * 0.625f, h * 0.045f, grey, tileOff)
        tap(x0, h * 0.56f, x1, h * 0.69f) { onSettings() }
    }

    private fun drawTopBar(c: Canvas, w: Float, h: Float) {
        circle(c, w * 0.125f, h * 0.1f, h * 0.045f, accent)
        label(c, "И", w * 0.125f, h * 0.1f + h * 0.015f, 36 * u, white, true, true)
        label(c, "Игрок", w * 0.165f, h * 0.1f + h * 0.012f, 34 * u, white, false, true)

        box(c, w * 0.8f, h * 0.05f, w * 0.97f, h * 0.15f, panel, 30 * u)
        label(c, "C 100   G 0", w * 0.885f, h * 0.1f + h * 0.012f, 30 * u, grey, true, true)
    }

    private fun drawTitle(c: Canvas, w: Float, h: Float) {
        label(c, "NOXFIRE", w * 0.55f + 5 * u, h * 0.4f + 5 * u, 120 * u, 0xFF050810.toInt(), true, true)
        label(c, "NOXFIRE", w * 0.55f, h * 0.4f, 120 * u, white, true, true)
        box(c, w * 0.55f - w * 0.07f, h * 0.45f, w * 0.55f + w * 0.07f, h * 0.45f + 6 * u, accent, 3 * u)
        label(c, "СПЕЦНАЗ ПРОТИВ ТЕРРОРИСТОВ", w * 0.55f, h * 0.52f, 30 * u, grey, true)
    }

    private fun drawPlay(c: Canvas, w: Float, h: Float) {
        // подпись режима: плашка, нажатие открывает выбор
        val modeText = mode?.let { "${it.title.uppercase()} ${it.size}   ·   сменить" } ?: "ВЫБЕРИТЕ РЕЖИМ"
        box(c, w * 0.64f, h * 0.67f, w * 0.97f, h * 0.745f, panel, 28 * u)
        label(c, modeText, w * 0.805f, h * 0.715f + 10 * u, 28 * u, if (mode == null) accent else grey, true, true)
        tap(w * 0.64f, h * 0.67f, w * 0.97f, h * 0.745f) { onModes() }

        val counting = countStart >= 0
        val playText = if (counting) {
            val elapsed = SystemClock.uptimeMillis() - countStart
            val left = (countSeconds - elapsed / 1000L).toInt().coerceAtLeast(1)
            if (elapsed >= countSeconds * 1000L) {
                countStart = -1L
                mode?.let { m -> post { onStart(m) } }
                "0"
            } else {
                postInvalidateOnAnimation()
                left.toString()
            }
        } else {
            "ИГРАТЬ"
        }
        // тень кнопки и сама кнопка
        val shadow = if (counting) orangeDark else greenDark
        box(c, w * 0.71f, h * 0.8f + 8 * u, w * 0.96f, h * 0.94f + 8 * u, shadow, 22 * u)
        val fill = if (counting) accent else green
        button(c, w * 0.71f, h * 0.8f, w * 0.96f, h * 0.94f, playText, fill, white, 48 * u) {
            val m = mode
            when {
                m == null -> onModes()
                countStart < 0 -> {
                    countStart = SystemClock.uptimeMillis()
                    invalidate()
                }
                else -> {
                    countStart = -1L
                    invalidate()
                }
            }
        }
    }
}
