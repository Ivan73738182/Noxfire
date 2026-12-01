package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.os.SystemClock

/**
 * Главное меню: слева верхняя кнопка меню и магазин, справа кнопка «Играть».
 * Пока режим не выбран, «Играть» открывает выбор режима. После выбора «Играть»
 * запускает отсчёт 5 секунд на самой кнопке, потом переход к загрузке.
 */
class MenuScreen(
    ctx: Context,
    private var mode: Mode?,
    private val onModes: () -> Unit,
    private val onShop: () -> Unit,
    private val onStart: (Mode) -> Unit,
) : Screen(ctx) {
    private var countStart = -1L
    private val countSeconds = 5

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        val grey = 0xFFB0C4E8.toInt()

        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        label(c, "NOXFIRE", w * 0.55f, h * 0.42f, 96 * u, 0xFF3A4A6A.toInt(), true, true)

        // левая панель: верхняя кнопка меню и магазин
        box(c, 0f, 0f, w * 0.09f, h * 0.14f, 0xFF2A3650.toInt(), 12 * u)
        label(c, "▶", w * 0.045f, h * 0.1f, 40 * u, white, true, true)
        tap(0f, 0f, w * 0.09f, h * 0.14f) { }
        box(c, 0f, h * 0.43f, w * 0.09f, h * 0.57f, 0xFF2A3650.toInt(), 12 * u)
        label(c, "🛒", w * 0.045f, h * 0.53f, 40 * u, white, true)
        tap(0f, h * 0.43f, w * 0.09f, h * 0.57f) { onShop() }

        // верхняя строка: имя и валюта
        label(c, "Игрок", w * 0.12f, h * 0.1f, 32 * u, white, false, true)
        label(c, "C 100   G 0", w * 0.97f, h * 0.1f, 32 * u, grey, false)

        // подпись режима и кнопка «Играть»
        val modeText = mode?.let { "${it.title.uppercase()} ${it.size}  ·  сменить" } ?: "ВЫБЕРИТЕ РЕЖИМ"
        label(c, modeText, w * 0.835f, h * 0.76f, 30 * u, grey, true)
        tap(w * 0.66f, h * 0.72f, w * 0.97f, h * 0.78f) { onModes() }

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
        val fill = if (counting) 0xFF8A6A2A.toInt() else 0xFF3AAA4A.toInt()
        button(c, w * 0.71f, h * 0.8f, w * 0.96f, h * 0.94f, playText, fill, white, 48 * u) {
            val m = mode
            when {
                m == null -> onModes()
                countStart < 0 -> {
                    countStart = SystemClock.uptimeMillis()
                    invalidate()
                }
                else -> {
                    // повторное нажатие отменяет отсчёт
                    countStart = -1L
                    invalidate()
                }
            }
        }
    }
}
