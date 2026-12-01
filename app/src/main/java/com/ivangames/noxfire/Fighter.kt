package com.ivangames.noxfire

/** Боец: игрок или бот. team 0 и 1, у каждой команды своя сторона арены. */
class Fighter(val team: Int, val isPlayer: Boolean) {
    var x = 0f
    var y = 0f
    var ang = 0f
    var hp = 100f
    val alive: Boolean get() = hp > 0f
    var ammo = MAG
    var reserve = RESERVE
    var reload = 0f
    var cd = 0f
    var hitFlash = 0f
    var wanderX = 0f
    var wanderY = 0f
    var wanderT = 0f

    companion object {
        const val MAG = 30
        const val RESERVE = 120
        const val RELOAD = 2f
        const val CD = 0.14f
        const val DMG = 34f
    }
}
