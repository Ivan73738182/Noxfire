package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas

/** Выбор режима: три карточки, кнопка «Выбрать режим» возвращает в меню. */
class ModeScreen(
    ctx: Context,
    current: Mode?,
    private val onBack: () -> Unit,
    private val onConfirm: (Mode) -> Unit,
) : Screen(ctx) {
    private var sel: Mode? = current

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        val grey = 0xFFB0C4E8.toInt()

        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        button(c, w * 0.02f, h * 0.03f, w * 0.12f, h * 0.2f, "←", 0xFF2A3650.toInt(), white, 40 * u) { onBack() }
        label(c, "ВЫБЕРИТЕ РЕЖИМ", w / 2f, h * 0.14f, 40 * u, white, true, true)

        val cardW = w * 0.27f
        val gap = w * 0.03f
        val top = h * 0.24f
        val bottom = h * 0.72f
        for ((i, m) in Mode.values().withIndex()) {
            val x0 = w * 0.05f + i * (cardW + gap)
            val x1 = x0 + cardW
            box(c, x0, top, x1, bottom, 0xFF26324A.toInt(), 16 * u)
            if (m == sel) outline(c, x0, top, x1, bottom, white, 16 * u, 4 * u)
            label(c, m.title.uppercase(), (x0 + x1) / 2f, top + (bottom - top) * 0.55f, 34 * u, white, true, true)
            label(c, m.size, (x0 + x1) / 2f, top + (bottom - top) * 0.78f, 30 * u, grey, true)
            tap(x0, top, x1, bottom) {
                sel = m
                invalidate()
            }
        }

        label(c, "Карта: Случайная (8)", w * 0.05f, h * 0.9f, 30 * u, grey, false)
        val chosen = sel
        val fill = if (chosen != null) 0xFF4F7BD6.toInt() else 0xFF3A4458.toInt()
        button(c, w * 0.66f, h * 0.8f, w * 0.96f, h * 0.93f, "ВЫБРАТЬ РЕЖИМ", fill, white, 34 * u) {
            chosen?.let { onConfirm(it) }
        }
    }
}
