package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas

/** Настройки пока пустые: заголовок и кнопка назад. */
class SettingsScreen(ctx: Context, private val onBack: () -> Unit) : Screen(ctx) {
    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val white = 0xFFFFFFFF.toInt()
        box(c, 0f, 0f, w, h, 0xFF0D131D.toInt())
        button(c, w * 0.02f, h * 0.03f, w * 0.12f, h * 0.2f, "←", 0xFF2A3A5C.toInt(), white, 40 * u) { onBack() }
        label(c, "НАСТРОЙКИ", w / 2f, h * 0.14f, 40 * u, white, true, true)
        label(c, "Пока пусто", w / 2f, h * 0.55f, 44 * u, 0xFFA9B8D6.toInt(), true)
    }
}
