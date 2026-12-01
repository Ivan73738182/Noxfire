package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.os.SystemClock

/** Загрузка: случайная карта слева, линия прогресса и совет. Потом вызывает onDone с названием карты. */
class LoadingScreen(
    ctx: Context,
    private val mode: Mode,
    private val onDone: (String) -> Unit,
) : Screen(ctx) {
    private val map = Model.MAPS.random()
    private val tip = Model.TIPS.random()
    private val startMs = SystemClock.uptimeMillis()
    private var finished = false

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        val grey = 0xFFB0C4E8.toInt()

        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        box(c, w * 0.05f, h * 0.12f, w * 0.42f, h * 0.8f, 0xFF26324A.toInt(), 20 * u)
        label(c, map.uppercase(), w * 0.235f, h * 0.5f, 44 * u, white, true, true)

        label(c, "Карта: $map", w * 0.46f, h * 0.2f, 40 * u, white, false, true)
        label(c, "${mode.title.uppercase()} ${mode.size}", w * 0.46f, h * 0.3f, 34 * u, grey, false)
        label(c, "Загрузка карты и всего нужного...", w * 0.46f, h * 0.45f, 30 * u, grey, false)

        val t = ((SystemClock.uptimeMillis() - startMs) / LOAD_MS.toFloat()).coerceIn(0f, 1f)
        box(c, w * 0.05f, h * 0.86f, w * 0.95f, h * 0.89f, 0xFF26324A.toInt(), 8 * u)
        box(c, w * 0.05f, h * 0.86f, w * 0.05f + w * 0.9f * t, h * 0.89f, 0xFF4F7BD6.toInt(), 8 * u)
        label(c, "${(t * 100).toInt()}%", w / 2f, h * 0.84f, 28 * u, white, true)
        label(c, "Совет: $tip", w / 2f, h * 0.96f, 28 * u, grey, true)

        if (t >= 1f) {
            if (!finished) {
                finished = true
                post { onDone(map) }
            }
        } else {
            postInvalidateOnAnimation()
        }
    }

    companion object {
        const val LOAD_MS = 3000L
    }
}
