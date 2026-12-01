package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas

/**
 * Заглушка игры. Пока: выбор команды (для командных режимов) и выход.
 * Арена, бои, закупка и боты будут в следующих шагах.
 */
class GameScreen(
    ctx: Context,
    private val mode: Mode,
    private val map: String,
    private val onExit: () -> Unit,
) : Screen(ctx) {
    private var team = -1   // 0 — террористы, 1 — спецназ

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        val grey = 0xFFB0C4E8.toInt()

        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        label(c, "${map.uppercase()} · ${mode.title.uppercase()} ${mode.size}", w * 0.05f, h * 0.12f, 34 * u, grey, false, true)
        button(c, w * 0.84f, h * 0.03f, w * 0.97f, h * 0.15f, "ВЫХОД", 0xFF2A3650.toInt(), white, 30 * u) { onExit() }

        if (mode.teams && team < 0) {
            label(c, "ВЫБЕРИ КОМАНДУ", w / 2f, h * 0.35f, 50 * u, white, true, true)
            button(c, w * 0.2f, h * 0.45f, w * 0.46f, h * 0.65f, "ТЕРРОРИСТЫ", 0xFFB0392E.toInt(), white, 36 * u) {
                team = 0
                invalidate()
            }
            button(c, w * 0.54f, h * 0.45f, w * 0.8f, h * 0.65f, "СПЕЦНАЗ", 0xFF3B5BA8.toInt(), white, 36 * u) {
                team = 1
                invalidate()
            }
        } else {
            val tn = when (team) {
                0 -> "ТЕРРОРИСТЫ"
                1 -> "СПЕЦНАЗ"
                else -> "ДУЭЛЬ"
            }
            label(c, "Команда: $tn", w / 2f, h * 0.45f, 50 * u, white, true, true)
            label(c, "Арена и бой появятся в следующем шаге", w / 2f, h * 0.56f, 32 * u, grey, true)
        }
    }
}
