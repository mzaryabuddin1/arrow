package com.example.arrow

import kotlin.math.abs
import kotlin.math.hypot

/** Colour regions of an EXTREME level. -1 = empty. */
const val BODY = 0
const val DARK = 1
const val PINK = 2
const val GOLD = 3

/** Big multi-colour animals on a [-1,1]x[-1,1] canvas (v grows downward). */
object Animals {
    class Animal(val name: String, val region: (Double, Double) -> Int)

    private fun ell(u: Double, v: Double, cx: Double, cy: Double, a: Double, b: Double): Boolean {
        val du = (u - cx) / a; val dv = (v - cy) / b
        return du * du + dv * dv <= 1.0
    }

    private fun seg(u: Double, v: Double, x1: Double, y1: Double, x2: Double, y2: Double, w: Double): Boolean {
        val dx = x2 - x1; val dy = y2 - y1
        val t = (((u - x1) * dx + (v - y1) * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
        return hypot(u - (x1 + t * dx), v - (y1 + t * dy)) <= w
    }

    private val elephant = Animal("Elephant") { u, v ->
        val head = ell(u, v, 0.32, -0.38, 0.43, 0.45)
        val body = ell(u, v, -0.18, 0.18, 0.6, 0.46)
        val trunk = seg(u, v, 0.6, -0.3, 0.83, 0.05, 0.14) || seg(u, v, 0.83, 0.05, 0.82, 0.62, 0.11) ||
            seg(u, v, 0.82, 0.62, 0.96, 0.6, 0.08)
        val legs = seg(u, v, -0.6, 0.4, -0.66, 0.9, 0.12) || seg(u, v, -0.24, 0.5, -0.24, 0.9, 0.11) ||
            seg(u, v, 0.08, 0.45, 0.1, 0.9, 0.11) || seg(u, v, 0.4, 0.2, 0.45, 0.9, 0.12)
        val tail = seg(u, v, -0.7, 0.05, -0.93, 0.35, 0.05)
        val tusk = seg(u, v, 0.55, -0.02, 0.62, 0.2, 0.06) || seg(u, v, 0.62, 0.2, 0.75, 0.24, 0.05)
        when {
            ell(u, v, 0.08, -0.4, 0.25, 0.38) -> PINK
            ell(u, v, 0.08, -0.4, 0.33, 0.46) -> DARK
            tusk -> GOLD
            ell(u, v, 0.48, -0.5, 0.07, 0.07) -> DARK
            head || body || trunk -> BODY
            tail -> DARK
            legs -> if (v > 0.8) DARK else BODY
            else -> -1
        }
    }

    private val butterfly = Animal("Butterfly") { u, v ->
        val x = abs(u)
        val up = ell(x, v, 0.5, -0.38, 0.47, 0.45)
        val low = ell(x, v, 0.4, 0.42, 0.37, 0.42)
        when {
            x < 0.09 && v > -0.55 && v < 0.75 -> DARK
            ell(x, v, 0.0, -0.62, 0.13, 0.13) -> DARK
            seg(x, v, 0.06, -0.68, 0.24, -0.96, 0.05) -> DARK
            ell(x, v, 0.54, -0.4, 0.17, 0.17) || ell(x, v, 0.42, 0.43, 0.14, 0.15) -> GOLD
            ell(x, v, 0.53, -0.39, 0.33, 0.32) || ell(x, v, 0.41, 0.42, 0.25, 0.29) -> PINK
            up || low -> BODY
            else -> -1
        }
    }

    private val fish = Animal("Fish") { u, v ->
        val body = ell(u, v, 0.15, 0.0, 0.72, 0.56)
        val tail = u in -0.98..-0.45 && abs(v) <= 0.1 + (-0.45 - u) * 1.15
        val fins = seg(u, v, -0.05, -0.5, 0.3, -0.78, 0.13) || seg(u, v, -0.05, 0.5, 0.25, 0.76, 0.12)
        when {
            ell(u, v, 0.55, -0.16, 0.08, 0.1) -> DARK
            ell(u, v, 0.55, -0.16, 0.16, 0.2) -> GOLD
            body && u > 0.3 && u < 0.42 -> DARK
            body && (u in -0.3..-0.14 || u in 0.02..0.18) -> PINK
            body -> BODY
            tail -> GOLD
            fins -> PINK
            else -> -1
        }
    }

    private val owl = Animal("Owl") { u, v ->
        val x = abs(u)
        val body = ell(u, v, 0.0, 0.08, 0.68, 0.76) || seg(x, v, 0.34, -0.55, 0.58, -0.9, 0.14)
        when {
            ell(x, v, 0.26, -0.3, 0.09, 0.09) -> DARK
            ell(x, v, 0.26, -0.3, 0.19, 0.19) -> GOLD
            ell(x, v, 0.26, -0.3, 0.29, 0.29) -> DARK
            x <= (0.15 - v) * 0.5 && v in -0.14..0.14 -> GOLD
            ell(u, v, 0.0, 0.46, 0.38, 0.36) -> PINK
            seg(x, v, 0.24, 0.8, 0.26, 0.93, 0.09) -> GOLD
            body && x > 0.45 && v > -0.05 -> DARK
            body -> BODY
            else -> -1
        }
    }

    /** The first extreme level is the elephant. */
    val classic = listOf(elephant, butterfly, fish, owl)
}
