package com.example.arrow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val MAX_LIVES = 3

class GameSession(val level: Level) {
    /** 0 = on board, 1 = sliding out, 2 = gone */
    val states = mutableStateListOf<Int>().also { l -> repeat(level.arrows.size) { l.add(0) } }
    val slide = level.arrows.map { Animatable(0f) }
    val shake = level.arrows.map { Animatable(1f) }
    var lives by mutableIntStateOf(MAX_LIVES)
    var won by mutableStateOf(false)
    var lost by mutableStateOf(false)
    var hint by mutableIntStateOf(-1)

    fun isBlocked(a: ArrowPiece): Boolean =
        level.ray(a).any { c ->
            val o = level.owner[c.y * level.cols + c.x]
            o != -1 && o != a.id && states[o] == 0
        }

    fun findFree(): Int = level.arrows.firstOrNull { states[it.id] == 0 && !isBlocked(it) }?.id ?: -1

    /** 0 = ignored, 1 = arrow slides out, 2 = blocked (life lost) */
    fun tap(scope: CoroutineScope, id: Int): Int {
        if (won || lost || lives <= 0 || states[id] != 0) return 0
        hint = -1
        val a = level.arrows[id]
        if (isBlocked(a)) {
            lives--
            scope.launch {
                shake[id].snapTo(0f)
                shake[id].animateTo(1f, tween(450))
            }
            if (lives <= 0) scope.launch { delay(600); lost = true }
            return 2
        }
        states[id] = 1
        val target = (level.ray(a).size + a.cells.size + 1).toFloat()
        scope.launch {
            slide[id].animateTo(
                target,
                tween((target * 22).toInt().coerceIn(140, 360), easing = CubicBezierEasing(0.5f, 0f, 0.9f, 0.6f))
            )
            states[id] = 2
            if (states.all { it == 2 }) won = true
        }
        return 1
    }
}
