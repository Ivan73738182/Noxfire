package com.ivangames.noxfire

/** Боец: игрок или бот. team 0 и 1, у каждой команды своя сторона арены. */
class Fighter(val team: Int, val isPlayer: Boolean) {
    var x = 0f
    var y = 0f
    var ang = 0f
    var sx = 0f          // точка спавна в этом раунде, нужна для закупки у спавна
    var sy = 0f
    var hp = 100f
    val alive: Boolean get() = hp > 0f

    var weapon = PISTOL
    var hasRifle = false
    private val mags = intArrayOf(30, 12, 0)
    private val reserves = intArrayOf(120, 36, 0)

    var reload = 0f
    var cd = 0f
    var hitFlash = 0f
    var wanderX = 0f
    var wanderY = 0f
    var wanderT = 0f
    var look: Look = Looks.forTeam(team, kotlin.random.Random.Default)
    var walk = 0f
    var moving = false
    var lastX = 0f
    var lastY = 0f
    var flash = 0f
    var atkT = -1f

    fun ammo(): Int = mags[weapon]
    fun setAmmo(v: Int) {
        mags[weapon] = v
    }

    fun reserve(): Int = reserves[weapon]
    fun setReserve(v: Int) {
        reserves[weapon] = v
    }

    /** Новый раунд: пистолет полный, автомата нет, пока не купит. */
    fun resetLoadout() {
        hasRifle = false
        weapon = PISTOL
        mags[RIFLE] = MAG_SIZE[RIFLE]
        reserves[RIFLE] = 120
        mags[PISTOL] = MAG_SIZE[PISTOL]
        reserves[PISTOL] = 36
        reload = 0f
        cd = 0f
    }

    /** Покупка автомата в фазу закупки: полный магазин и запас, сразу в руках. */
    fun buyRifle() {
        hasRifle = true
        mags[RIFLE] = MAG_SIZE[RIFLE]
        reserves[RIFLE] = 120
        weapon = RIFLE
        reload = 0f
    }

    companion object {
        const val RIFLE = 0
        const val PISTOL = 1
        const val KNIFE = 2
        val MAG_SIZE = intArrayOf(30, 12, 0)
        val CD = floatArrayOf(0.12f, 0.28f, 0.6f)
        val RELOAD = floatArrayOf(2f, 1.4f, 0f)
        val DMG = floatArrayOf(34f, 40f, 100f)
        val NAMES = arrayOf("АВТОМАТ", "ПИСТОЛЕТ", "НОЖ")
    }
}
