package com.ivangames.noxfire

import android.content.Context
import android.graphics.Canvas
import android.os.SystemClock
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Бой сверху. Левый стик — ходьба, правый — прицел и огонь (держать).
 * Фазы: разминка 60 с (один раз в начале матча), закупка 10 с (пока без магазина),
 * бой до конца раунда или 120 с, итог раунда 3 с. Матч до 7 побед (дуэль до 5).
 */
class GameScreen(
    ctx: Context,
    private val mode: Mode,
    private val map: String,
    private val onExit: () -> Unit,
) : Screen(ctx) {

    private enum class Phase { WARM, BUY, LIVE, END }

    private val arena = Arena(map)
    private val perTeam = if (mode == Mode.DUEL) 1 else 5
    private val winRounds = if (mode == Mode.DUEL) 5 else 7
    private val rnd = Random(map.hashCode() + 7)
    private val fighters = ArrayList<Fighter>()
    private val tracers = ArrayList<FloatArray>()   // x0, y0, x1, y1, время жизни

    private var myTeam = -1
    private var player: Fighter? = null
    private var started = false
    private var matchOver = false
    private var phase = Phase.WARM
    private var phaseT = 0f
    private var liveT = 0f
    private var scoreMine = 0
    private var scoreEnemy = 0
    private var resultText = ""
    private var lastMs = 0L
    private var camX = 30f
    private var camY = 20f

    private var moveId = -1
    private var moveOx = 0f
    private var moveOy = 0f
    private var mdx = 0f
    private var mdy = 0f
    private var aimId = -1
    private var aimOx = 0f
    private var aimOy = 0f
    private var adx = 0f
    private var ady = 0f

    private val white = 0xFFFFFFFF.toInt()
    private val grey = 0xFFA9B8D6.toInt()
    private val mineCol = 0xFF3B7BD6.toInt()
    private val enemyCol = 0xFFD65050.toInt()

    init {
        // дуэль без выбора команды: сразу в бой
        if (mode == Mode.DUEL) startMatch(0)
    }

    private fun startMatch(team: Int) {
        myTeam = team
        fighters.clear()
        for (t in 0..1) for (i in 0 until perTeam) fighters.add(Fighter(t, t == team && i == 0))
        player = fighters.first { it.isPlayer }
        scoreMine = 0
        scoreEnemy = 0
        matchOver = false
        started = true
        spawnAll()
        enterPhase(Phase.WARM, 60f)
    }

    private fun spawnAll() {
        for (f in fighters) {
            val idx = fighters.filter { it.team == f.team }.indexOf(f)
            val step = if (perTeam > 1) 32f / (perTeam - 1) else 0f
            f.x = arena.spawnX(f.team) + (rnd.nextFloat() * 2f - 1f) * 0.8f
            f.y = if (perTeam == 1) 20f else 4f + idx * step
            f.hp = 100f
            f.ammo = Fighter.MAG
            f.reserve = Fighter.RESERVE
            f.reload = 0f
            f.cd = 0f
            f.ang = if (f.team == 0) 0f else 3.1415927f
        }
    }

    private fun enterPhase(p: Phase, dur: Float) {
        phase = p
        phaseT = dur
        if (p == Phase.LIVE) liveT = 0f
    }

    private fun update(dt: Float) {
        for (tr in tracers) tr[4] -= dt
        tracers.removeAll { it[4] <= 0f }
        for (f in fighters) {
            if (f.hitFlash > 0f) f.hitFlash -= dt
            if (f.cd > 0f) f.cd -= dt
            if (f.reload > 0f) {
                f.reload -= dt
                if (f.reload <= 0f) reloadDone(f)
            }
        }
        phaseT -= dt
        val p = player
        when (phase) {
            Phase.WARM -> {
                if (p != null) playerMove(p, dt)
                if (phaseT <= 0f) enterPhase(Phase.BUY, 10f)
            }
            Phase.BUY -> {
                if (p != null) playerMove(p, dt)
                if (phaseT <= 0f) enterPhase(Phase.LIVE, 0f)
            }
            Phase.LIVE -> {
                liveT += dt
                if (p != null) {
                    playerMove(p, dt)
                    playerAim(p)
                }
                for (f in fighters) if (!f.isPlayer && f.alive) botThink(f, dt)
                checkRoundEnd()
                if (phase == Phase.LIVE && liveT >= 120f) endRound(-1)
            }
            Phase.END -> {
                if (phaseT <= 0f && !matchOver) {
                    spawnAll()
                    enterPhase(Phase.BUY, 10f)
                }
            }
        }
    }

    private fun checkRoundEnd() {
        val mine = fighters.count { it.team == myTeam && it.alive }
        val theirs = fighters.count { it.team != myTeam && it.alive }
        if (mine == 0 || theirs == 0) {
            val winner = if (mine > 0) myTeam else if (theirs > 0) 1 - myTeam else -1
            endRound(winner)
        }
    }

    private fun endRound(winner: Int) {
        when (winner) {
            myTeam -> {
                scoreMine++
                resultText = "РАУНД ВЫИГРАН"
            }
            -1 -> resultText = "НИЧЬЯ"
            else -> {
                scoreEnemy++
                resultText = "РАУНД ПРОИГРАН"
            }
        }
        if (scoreMine >= winRounds || scoreEnemy >= winRounds) {
            matchOver = true
            resultText = if (scoreMine > scoreEnemy) "ПОБЕДА В МАТЧЕ" else "ПОРАЖЕНИЕ В МАТЧЕ"
        }
        enterPhase(Phase.END, 3f)
    }

    // ---- движение и стрельба ----

    private fun tryMove(f: Fighter, nx: Float, ny: Float) {
        val r = 0.4f
        if (!arena.blocked(nx, f.y, r)) f.x = nx
        if (!arena.blocked(f.x, ny, r)) f.y = ny
    }

    private fun moveBy(f: Fighter, ux: Float, uy: Float, dist: Float) {
        tryMove(f, f.x + ux * dist, f.y + uy * dist)
    }

    private fun playerMove(p: Fighter, dt: Float) {
        if (!p.alive) return
        if (abs(mdx) + abs(mdy) < 0.05f) return
        tryMove(p, p.x + mdx * 4.2f * dt, p.y + mdy * 4.2f * dt)
    }

    private fun playerAim(p: Fighter) {
        if (!p.alive) return
        val mag = sqrt(adx * adx + ady * ady)
        if (mag < 0.05f) return
        p.ang = atan2(ady, adx)
        if (mag > 0.35f) fire(p)
    }

    private fun startReload(s: Fighter) {
        if (s.reload <= 0f && s.reserve > 0 && s.ammo < Fighter.MAG) s.reload = Fighter.RELOAD
    }

    private fun reloadDone(s: Fighter) {
        val take = minOf(Fighter.MAG - s.ammo, s.reserve)
        s.ammo += take
        s.reserve -= take
    }

    private fun fire(s: Fighter) {
        if (!s.alive || s.cd > 0f) return
        if (s.reload > 0f) return
        if (s.ammo <= 0) {
            startReload(s)
            return
        }
        if (phase != Phase.LIVE) return
        s.ammo--
        s.cd = Fighter.CD
        val spread = if (s.isPlayer) 0f else (rnd.nextFloat() - 0.5f) * 0.25f
        val a = s.ang + spread
        val dx = cos(a)
        val dy = sin(a)
        var hitD = arena.rayWallDist(s.x, s.y, dx, dy, 60f)
        var hit: Fighter? = null
        for (t in fighters) {
            if (t.team == s.team || !t.alive) continue
            val rx = t.x - s.x
            val ry = t.y - s.y
            val along = rx * dx + ry * dy
            if (along <= 0.3f || along >= hitD) continue
            val perp = abs(rx * dy - ry * dx)
            if (perp < 0.45f) {
                hitD = along
                hit = t
            }
        }
        hit?.let {
            it.hp -= Fighter.DMG
            it.hitFlash = 0.2f
        }
        tracers.add(floatArrayOf(s.x + dx * 0.5f, s.y + dy * 0.5f, s.x + dx * hitD, s.y + dy * hitD, 0.1f))
    }

    private fun dist(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax
        val dy = by - ay
        return sqrt(dx * dx + dy * dy)
    }

    private fun botThink(f: Fighter, dt: Float) {
        var target: Fighter? = null
        var bestD = 1e9f
        for (e in fighters) {
            if (e.team == f.team || !e.alive) continue
            val d = dist(f.x, f.y, e.x, e.y)
            if (d < 26f && d < bestD && arena.lineClear(f.x, f.y, e.x, e.y)) {
                bestD = d
                target = e
            }
        }
        val tg = target
        if (tg != null) {
            f.ang = atan2(tg.y - f.y, tg.x - f.x)
            if (bestD > 9f) moveBy(f, cos(f.ang), sin(f.ang), 2.6f * dt)
            if (f.ammo == 0) startReload(f)
            if (f.cd <= 0f && f.reload <= 0f) fire(f)
        } else {
            f.wanderT -= dt
            if (f.wanderT <= 0f) {
                f.wanderT = 4f + rnd.nextFloat() * 4f
                f.wanderX = if (f.team == 0) 4f + rnd.nextFloat() * 28f else 28f + rnd.nextFloat() * 28f
                f.wanderY = 3f + rnd.nextFloat() * 34f
            }
            val dx = f.wanderX - f.x
            val dy = f.wanderY - f.y
            val len = sqrt(dx * dx + dy * dy)
            if (len > 0.5f) {
                moveBy(f, dx / len, dy / len, 2.2f * dt)
                f.ang = atan2(dy, dx)
            }
        }
    }

    // ---- управление касанием ----

    private fun stickVec(dx: Float, dy: Float): FloatArray {
        val r = height * 0.11f
        val len = sqrt(dx * dx + dy * dy)
        val k = if (len > r) r / len else 1f
        return floatArrayOf(dx * k / r, dy * k / r)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!started) return super.onTouchEvent(e)
        val w = width.toFloat()
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                down(e.getPointerId(i), e.getX(i), e.getY(i), w)
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.pointerCount) move(e.getPointerId(i), e.getX(i), e.getY(i))
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val i = e.actionIndex
                up(e.getPointerId(i), e.getX(i), e.getY(i))
            }
        }
        return true
    }

    private fun down(id: Int, x: Float, y: Float, w: Float) {
        if (isOnTap(x, y)) return
        if (x < w * 0.5f) {
            if (moveId == -1) {
                moveId = id
                moveOx = x
                moveOy = y
                mdx = 0f
                mdy = 0f
            }
        } else if (aimId == -1) {
            aimId = id
            aimOx = x
            aimOy = y
            adx = 0f
            ady = 0f
        }
    }

    private fun move(id: Int, x: Float, y: Float) {
        if (id == moveId) {
            val s = stickVec(x - moveOx, y - moveOy)
            mdx = s[0]
            mdy = s[1]
        }
        if (id == aimId) {
            val s = stickVec(x - aimOx, y - aimOy)
            adx = s[0]
            ady = s[1]
        }
    }

    private fun up(id: Int, x: Float, y: Float) {
        if (id == moveId) {
            moveId = -1
            mdx = 0f
            mdy = 0f
            return
        }
        if (id == aimId) {
            aimId = -1
            adx = 0f
            ady = 0f
            return
        }
        tapAt(x, y)
    }

    // ---- отрисовка ----

    private fun canSee(f: Fighter): Boolean {
        val p = player ?: return false
        if (!p.alive) return false
        return dist(p.x, p.y, f.x, f.y) < 30f && arena.lineClear(p.x, p.y, f.x, f.y)
    }

    override fun drawScreen(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val now = SystemClock.uptimeMillis()
        val dt = if (lastMs == 0L) 0f else ((now - lastMs) / 1000f).coerceAtMost(0.05f)
        lastMs = now

        if (!started) {
            drawTeamPick(c, w, h)
            return
        }
        update(dt)
        drawWorld(c, w, h)
        drawHud(c, w, h)
        postInvalidateOnAnimation()
    }

    private fun drawTeamPick(c: Canvas, w: Float, h: Float) {
        box(c, 0f, 0f, w, h, 0xFF141B26.toInt())
        label(c, "${map.uppercase()} · ${mode.title.uppercase()} ${mode.size}", w * 0.05f, h * 0.12f, 34 * u, grey, false, true)
        button(c, w * 0.84f, h * 0.03f, w * 0.97f, h * 0.15f, "ВЫХОД", 0xFF2A3A5C.toInt(), white, 30 * u) { onExit() }
        label(c, "ВЫБЕРИ КОМАНДУ", w / 2f, h * 0.35f, 50 * u, white, true, true)
        button(c, w * 0.2f, h * 0.45f, w * 0.46f, h * 0.65f, "ТЕРРОРИСТЫ", 0xFFB0392E.toInt(), white, 36 * u) { startMatch(0); invalidate() }
        button(c, w * 0.54f, h * 0.45f, w * 0.8f, h * 0.65f, "СПЕЦНАЗ", 0xFF3B5BA8.toInt(), white, 36 * u) { startMatch(1); invalidate() }
    }

    private fun drawWorld(c: Canvas, w: Float, h: Float) {
        val ppm = h / 18f
        val p = player
        if (p != null && p.alive) {
            camX = p.x
            camY = p.y
        }
        box(c, 0f, 0f, w, h, 0xFF3D4A37.toInt())
        for (wl in arena.walls) {
            box(c, sx(wl.x0, w, ppm), sy(wl.y0, h, ppm), sx(wl.x1, w, ppm), sy(wl.y1, h, ppm), 0xFF5E5A52.toInt(), 3 * u)
        }
        for (tr in tracers) {
            line(c, sx(tr[0], w, ppm), sy(tr[1], h, ppm), sx(tr[2], w, ppm), sy(tr[3], h, ppm), 0xFFFFE08A.toInt(), 3 * u)
        }
        for (f in fighters) {
            if (!f.alive) continue
            val mine = f.team == myTeam
            if (!mine && !canSee(f)) continue
            val px = sx(f.x, w, ppm)
            val py = sy(f.y, h, ppm)
            val r = 0.4f * ppm
            if (f.isPlayer) circle(c, px, py, r + 3 * u, white)
            circle(c, px, py, r, if (mine) mineCol else enemyCol)
            line(c, px, py, px + cos(f.ang) * 0.7f * ppm, py + sin(f.ang) * 0.7f * ppm, white, 3 * u)
            if (f.hitFlash > 0f) circle(c, px, py, r * 0.5f, white)
        }
    }

    private fun sx(x: Float, w: Float, ppm: Float): Float = w / 2f + (x - camX) * ppm
    private fun sy(y: Float, h: Float, ppm: Float): Float = h / 2f + (y - camY) * ppm

    private fun drawHud(c: Canvas, w: Float, h: Float) {
        val mine = fighters.count { it.team == myTeam && it.alive }
        val theirs = fighters.count { it.team != myTeam && it.alive }
        label(c, "СВОИ $mine   ВРАГИ $theirs", w / 2f, h * 0.07f, 36 * u, white, true, true)
        label(c, "$scoreMine : $scoreEnemy", w / 2f, h * 0.13f, 30 * u, grey, true, true)

        val phaseText = when (phase) {
            Phase.WARM -> "РАЗМИНКА ${phaseT.toInt().coerceAtLeast(0)}"
            Phase.BUY -> "ЗАКУПКА ${phaseT.toInt().coerceAtLeast(0)}  (скоро)"
            Phase.LIVE -> "БОЙ ${(120f - liveT).toInt().coerceAtLeast(0)}"
            Phase.END -> resultText
        }
        label(c, phaseText, w / 2f, h * 0.22f, 34 * u, 0xFFFFD27A.toInt(), true, true)

        val p = player
        if (p != null && !p.alive && phase != Phase.END) {
            label(c, "ВЫ ПОГИБЛИ, ЖДИТЕ РАУНД", w / 2f, h * 0.4f, 36 * u, enemyCol, true, true)
        }
        if (matchOver) {
            label(c, resultText, w / 2f, h * 0.46f, 60 * u, white, true, true)
            button(c, w * 0.38f, h * 0.55f, w * 0.62f, h * 0.7f, "В МЕНЮ", 0xFF3AAA4A.toInt(), white, 36 * u) { onExit() }
        }

        // стики: фиксированные подсказки, активный стик — ползунок
        val r = h * 0.11f
        outline(c, w * 0.14f - r, h * 0.72f - r, w * 0.14f + r, h * 0.72f + r, grey, r, 3 * u)
        outline(c, w * 0.86f - r, h * 0.72f - r, w * 0.86f + r, h * 0.72f + r, grey, r, 3 * u)
        if (moveId != -1) {
            circle(c, moveOx + mdx * r, moveOy + mdy * r, r * 0.35f, white)
        }
        if (aimId != -1) {
            circle(c, aimOx + adx * r, aimOy + ady * r, r * 0.35f, enemyCol)
        }

        // патроны, перезарядка, выход
        val wp = p
        val ammo = wp?.ammo ?: 0
        val reserve = wp?.reserve ?: 0
        label(c, "АВТОМАТ", w * 0.96f, h * 0.5f, 30 * u, 0xFFFFD27A.toInt(), false, true)
        label(c, "$ammo / $reserve", w * 0.96f, h * 0.56f, 40 * u, white, false, true)
        button(c, w * 0.8f, h * 0.6f, w * 0.94f, h * 0.7f, "ПЕРЕЗ.", 0xFF2A3A5C.toInt(), white, 28 * u) {
            player?.let { startReload(it) }
        }
        button(c, w * 0.84f, h * 0.03f, w * 0.97f, h * 0.15f, "ВЫХОД", 0xFF2A3A5C.toInt(), white, 30 * u) { onExit() }
    }
}
