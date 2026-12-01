package com.ivangames.noxfire

import kotlin.random.Random

/** Внешность бойца: кожа, одежда, волосы, головной убор (как в SectorZ). */
class Look(val skin: Int, val shirt: Int, val pants: Int, val hair: Int, val hat: Int, val hatColor: Int)

object Looks {
    /** Террористы: три внешности, выбираются случайно. */
    val terror = arrayOf(
        Look(0xFF8D5524.toInt(), 0xFF5B4B3A.toInt(), 0xFF3A3A3A.toInt(), 0xFF111111.toInt(), 2, 0xFF212121.toInt()),
        Look(0xFFE0AC69.toInt(), 0xFF6B3A3A.toInt(), 0xFF2B2B2B.toInt(), 0xFF1B1B1B.toInt(), 0, 0xFF000000.toInt()),
        Look(0xFFC68642.toInt(), 0xFF4F4A3A.toInt(), 0xFF5A5040.toInt(), 0xFF111111.toInt(), 1, 0xFF5D4037.toInt()),
    )

    /** Спецназ: три внешности в шлемах и кепках, выбираются случайно. */
    val spec = arrayOf(
        Look(0xFFFFDBAC.toInt(), 0xFF4A5B3A.toInt(), 0xFF434C30.toInt(), 0xFF5A3A1A.toInt(), 3, 0xFF4C5B3A.toInt()),
        Look(0xFFF1C27D.toInt(), 0xFF3C4A5C.toInt(), 0xFF2C3E50.toInt(), 0xFF1B1B1B.toInt(), 3, 0xFF3C4A5C.toInt()),
        Look(0xFFE0AC69.toInt(), 0xFF555555.toInt(), 0xFF37474F.toInt(), 0xFF111111.toInt(), 1, 0xFF555555.toInt()),
    )

    fun forTeam(team: Int, rnd: Random): Look {
        val set = if (team == 0) terror else spec
        return set[rnd.nextInt(set.size)]
    }
}
