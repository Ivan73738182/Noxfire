package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas

/** Магазин пока пустой: только заголовок и кнопка назад. */
class ShopScreen(ctx: Context, private val onBack: () -> Unit) : Screen(ctx) {
    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        button(c, w * 0.02f, h * 0.03f, w * 0.12f, h * 0.2f, "←", 0xFF2A3650.toInt(), white, 40 * u) { onBack() }
        label(c, "МАГАЗИН", w / 2f, h * 0.14f, 40 * u, white, true, true)
        label(c, "Пока пусто", w / 2f, h * 0.55f, 44 * u, 0xFFB0C4E8.toInt(), true)
    }
}
