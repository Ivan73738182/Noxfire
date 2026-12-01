package com.ivangames.noxfire

import kotlin.math.sqrt
import kotlin.random.Random

/** Стена или ящик на плоскости, в метрах. */
class Wall(val x0: Float, val y0: Float, val x1: Float, val y1: Float)

/** Арена 60×40 м с ящиками. Зоны спавна у краёв (по 12 м) свободны. */
class Arena(seedName: String) {
    val w = 60f
    val h = 40f
    val walls = ArrayList<Wall>()

    init {
        // внешние стены
        walls.add(Wall(-1f, -1f, w + 1f, 0f))
        walls.add(Wall(-1f, h, w + 1f, h + 1f))
        walls.add(Wall(-1f, 0f, 0f, h))
        walls.add(Wall(w, 0f, w + 1f, h))
        // ящики, расставлены по названию карты
        val rnd = Random(seedName.hashCode())
        var placed = 0
        var tries = 0
        while (placed < 16 && tries < 800) {
            tries++
            val bw = 2f + rnd.nextFloat() * 3f
            val bh = 1.5f + rnd.nextFloat() * 2f
            val x = 12f + rnd.nextFloat() * (w - 24f - bw)
            val y = 2f + rnd.nextFloat() * (h - 4f - bh)
            val cand = Wall(x, y, x + bw, y + bh)
            if (walls.none { overlaps(it, cand, 1.2f) }) {
                walls.add(cand)
                placed++
            }
        }
    }

    private fun overlaps(a: Wall, b: Wall, pad: Float): Boolean =
        b.x0 < a.x1 + pad && b.x1 > a.x0 - pad && b.y0 < a.y1 + pad && b.y1 > a.y0 - pad

    /** Круг радиуса r в точке (x, y) касается стены. */
    fun blocked(x: Float, y: Float, r: Float): Boolean =
        walls.any { x + r > it.x0 && x - r < it.x1 && y + r > it.y0 && y - r < it.y1 }

    /** Отрезок от (x0, y0) до (x1, y1) не пересекает стены. */
    fun lineClear(x0: Float, y0: Float, x1: Float, y1: Float): Boolean {
        val dx = x1 - x0
        val dy = y1 - y0
        val len = sqrt(dx * dx + dy * dy)
        val steps = (len / 0.25f).toInt().coerceAtLeast(1)
        for (i in 1 until steps) {
            val t = i.toFloat() / steps
            val x = x0 + dx * t
            val y = y0 + dy * t
            if (walls.any { x > it.x0 && x < it.x1 && y > it.y0 && y < it.y1 }) return false
        }
        return true
    }

    /** Расстояние до первой стены по лучу, или maxD, если стен нет. */
    fun rayWallDist(x0: Float, y0: Float, dx: Float, dy: Float, maxD: Float): Float {
        var d = 0.2f
        while (d < maxD) {
            val x = x0 + dx * d
            val y = y0 + dy * d
            if (walls.any { x > it.x0 && x < it.x1 && y > it.y0 && y < it.y1 }) return d
            d += 0.1f
        }
        return maxD
    }

    fun spawnX(team: Int): Float = if (team == 0) 5f else w - 5f
}
