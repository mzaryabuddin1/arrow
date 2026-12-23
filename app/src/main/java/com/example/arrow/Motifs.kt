package com.example.arrow

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin

private fun e(u: Double, v: Double, cx: Double, cy: Double, a: Double, b: Double = a): Boolean {
    val du = (u - cx) / a; val dv = (v - cy) / b
    return du * du + dv * dv <= 1.0
}

private fun s(u: Double, v: Double, x1: Double, y1: Double, x2: Double, y2: Double, w: Double): Boolean {
    val dx = x2 - x1; val dy = y2 - y1
    val t = (((u - x1) * dx + (v - y1) * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
    return hypot(u - (x1 + t * dx), v - (y1 + t * dy)) <= w
}

private fun tri(u: Double, v: Double, x1: Double, y1: Double, x2: Double, y2: Double, x3: Double, y3: Double): Boolean {
    fun sg(ax: Double, ay: Double, bx: Double, by: Double) = (u - bx) * (ay - by) - (ax - bx) * (v - by)
    val d1 = sg(x1, y1, x2, y2); val d2 = sg(x2, y2, x3, y3); val d3 = sg(x3, y3, x1, y1)
    return !((d1 < 0 || d2 < 0 || d3 < 0) && (d1 > 0 || d2 > 0 || d3 > 0))
}

/** Angle around (cx,cy) as a fraction 0..1. */
private fun turn(u: Double, v: Double, cx: Double = 0.0, cy: Double = 0.0): Double {
    val t = atan2(v - cy, u - cx) / (2 * PI)
    return if (t < 0) t + 1 else t
}

private fun an(name: String, f: (Double, Double) -> Int) = Animals.Animal(name, f)

/** A big hand-drawn gallery plus endless procedural patterns, so no two EXTREME levels look alike. */
object Motifs {
    private val cat = an("Cat") { u, v ->
        val x = abs(u)
        when {
            e(x, v, 0.32, -0.02, 0.07, 0.15) -> DARK
            e(x, v, 0.32, -0.02, 0.17, 0.2) -> GOLD
            tri(u, v, -0.12, 0.2, 0.12, 0.2, 0.0, 0.33) -> PINK
            s(x, v, 0.45, 0.32, 0.97, 0.2, 0.05) || s(x, v, 0.45, 0.45, 0.97, 0.5, 0.05) -> DARK
            tri(x, v, 0.4, -0.45, 0.68, -0.82, 0.72, -0.3) -> PINK
            tri(x, v, 0.25, -0.35, 0.78, -0.97, 0.82, -0.12) -> DARK
            e(u, v, 0.0, 0.12, 0.85, 0.72) -> BODY
            else -> -1
        }
    }

    private val penguin = an("Penguin") { u, v ->
        val x = abs(u)
        when {
            tri(u, v, -0.14, -0.4, 0.14, -0.4, 0.0, -0.2) -> GOLD
            e(x, v, 0.22, -0.52, 0.1, 0.1) -> BODY
            e(x, v, 0.27, 0.92, 0.22, 0.08) -> GOLD
            e(u, v, 0.0, 0.25, 0.42, 0.62) -> BODY
            e(u, v, 0.0, 0.08, 0.65, 0.85) -> DARK
            s(x, v, 0.65, 0.0, 0.88, 0.5, 0.11) -> DARK
            else -> -1
        }
    }

    private val rocket = an("Rocket") { u, v ->
        val x = abs(u)
        val hw = if (v < -0.2) 0.36 * kotlin.math.sqrt(((v + 0.95) / 0.75).coerceAtLeast(0.0)) else 0.36
        val body = v in -0.95..0.5 && x <= hw
        when {
            e(u, v, 0.0, -0.12, 0.17) -> GOLD
            e(u, v, 0.0, -0.12, 0.25) -> DARK
            v in 0.5..0.97 && x <= (0.97 - v) / 0.47 * 0.14 -> GOLD
            v in 0.5..0.97 && x <= (0.97 - v) / 0.47 * 0.28 -> PINK
            body && v < -0.55 -> PINK
            body && v in 0.22..0.34 -> DARK
            body -> BODY
            tri(x, v, 0.3, 0.05, 0.72, 0.65, 0.3, 0.6) -> PINK
            else -> -1
        }
    }

    private val turtle = an("Turtle") { u, v ->
        val x = abs(u)
        when {
            e(u, v, 0.0, 0.05, 0.23, 0.2) -> GOLD
            e(u, v, 0.0, 0.05, 0.5, 0.43) -> PINK
            e(u, v, 0.0, 0.05, 0.66, 0.58) -> DARK
            e(u, v, 0.0, -0.72, 0.18, 0.22) -> BODY
            e(x, v, 0.62, -0.38, 0.24, 0.15) || e(x, v, 0.58, 0.5, 0.22, 0.15) -> BODY
            tri(u, v, -0.08, 0.6, 0.08, 0.6, 0.0, 0.9) -> BODY
            else -> -1
        }
    }

    private val octopus = an("Octopus") { u, v ->
        val x = abs(u)
        var tent = false
        if (v in 0.1..0.97) for (j in 0 until 8) {
            val x0 = -0.72 + 0.2057 * j
            val cx = x0 + 0.1 * sin(v * 7 + j * 1.3)
            if (abs(u - cx) < 0.085 + (0.97 - v) * 0.0 && (v < 0.9 || e(u, v, cx, 0.9, 0.085, 0.07))) tent = true
        }
        when {
            e(x, v, 0.26, -0.3, 0.08, 0.1) -> DARK
            e(x, v, 0.26, -0.3, 0.16, 0.2) -> GOLD
            e(x, v, 0.0, -0.78, 0.0001, 0.0001) -> DARK
            e(u, v, 0.0, -0.3, 0.64, 0.58) -> BODY
            tent -> PINK
            else -> -1
        }
    }

    private val crab = an("Crab") { u, v ->
        val x = abs(u)
        when {
            e(x, v, 0.28, -0.46, 0.1) -> GOLD
            s(x, v, 0.26, -0.1, 0.28, -0.4, 0.05) -> DARK
            e(u, v, 0.0, 0.2, 0.34, 0.2) -> BODY
            e(u, v, 0.0, 0.15, 0.62, 0.42) -> PINK
            e(x, v, 0.8, -0.42, 0.18, 0.22) -> GOLD
            s(x, v, 0.55, 0.05, 0.8, -0.25, 0.09) -> GOLD
            s(x, v, 0.5, 0.4, 0.92, 0.55, 0.07) || s(x, v, 0.4, 0.5, 0.8, 0.85, 0.07) -> DARK
            else -> -1
        }
    }

    private val snail = an("Snail") { u, v ->
        val r = hypot(u - 0.2, v + 0.12)
        when {
            e(u, v, -0.84, -0.06, 0.04) -> DARK
            r < 0.52 -> if (r > 0.46) DARK else if (((turn(u, v, 0.2, -0.12) + r * 2.6) % 1.0) < 0.5) PINK else GOLD
            s(u, v, -0.9, -0.2, -0.95, -0.62, 0.06) || s(u, v, -0.72, -0.2, -0.62, -0.62, 0.06) -> DARK
            e(u, v, -0.78, -0.02, 0.19, 0.17) -> BODY
            s(u, v, -0.64, 0.55, -0.78, 0.05, 0.14) -> BODY
            e(u, v, -0.02, 0.7, 0.95, 0.2) -> BODY
            else -> -1
        }
    }

    private val sailboat = an("Sailboat") { u, v ->
        when {
            v > 0.8 + 0.05 * sin(u * 10) -> BODY
            e(u, v, -0.68, -0.68, 0.17) -> GOLD
            s(u, v, 0.0, -0.92, 0.0, 0.52, 0.035) -> DARK
            tri(u, v, 0.06, -0.9, 0.06, 0.44, 0.78, 0.44) -> PINK
            tri(u, v, -0.06, -0.62, -0.06, 0.44, -0.62, 0.44) -> GOLD
            v in 0.5..0.8 && abs(u) <= 0.85 - (v - 0.5) * 0.9 -> DARK
            else -> -1
        }
    }

    private val tree = an("Apple Tree") { u, v ->
        when {
            e(u, v, 0.75, -0.75, 0.18) -> GOLD
            e(u, v, -0.28, -0.42, 0.1) || e(u, v, 0.27, -0.22, 0.1) || e(u, v, 0.0, -0.66, 0.1) || e(u, v, -0.33, -0.05, 0.1) -> PINK
            e(u, v, 0.0, -0.35, 0.62, 0.52) || e(u, v, -0.35, -0.12, 0.38, 0.3) || e(u, v, 0.35, -0.12, 0.38, 0.3) -> BODY
            v > 0.9 -> GOLD
            abs(u) < 0.11 + maxOf(0.0, v - 0.75) * 0.8 && v > 0.1 -> DARK
            else -> -1
        }
    }

    private val house = an("House") { u, v ->
        when {
            e(u, v, -0.75, -0.75, 0.15) -> GOLD
            u in 0.36..0.5 && v in -0.8..-0.3 -> DARK
            tri(u, v, -0.85, -0.1, 0.85, -0.1, 0.0, -0.8) -> PINK
            abs(u) in 0.0..0.15 && v in 0.32..0.85 -> DARK
            abs(u) in 0.27..0.47 && v in 0.0..0.22 -> GOLD
            abs(u) <= 0.62 && v in -0.1..0.85 -> BODY
            v > 0.85 -> DARK
            else -> -1
        }
    }

    private val whale = an("Whale") { u, v ->
        val body = e(u, v, -0.1, 0.22, 0.82, 0.5)
        when {
            v > 0.84 + 0.04 * sin(u * 9) -> DARK
            e(u, v, -0.55, 0.08, 0.07) -> DARK
            s(u, v, -0.4, -0.3, -0.52, -0.66, 0.05) || s(u, v, -0.4, -0.3, -0.28, -0.66, 0.05) -> GOLD
            s(u, v, -0.4, -0.3, -0.4, -0.7, 0.05) -> GOLD
            body && v > 0.36 -> PINK
            body -> BODY
            s(u, v, 0.65, 0.1, 0.9, -0.3, 0.11) || e(u, v, 0.88, -0.38, 0.12, 0.22) -> BODY
            else -> -1
        }
    }

    private val duck = an("Duck") { u, v ->
        when {
            v > 0.72 + 0.04 * sin(u * 10) -> BODY
            e(u, v, 0.36, -0.52, 0.06) -> DARK
            tri(u, v, 0.52, -0.52, 0.52, -0.3, 0.9, -0.4) -> PINK
            e(u, v, -0.05, 0.32, 0.38, 0.24) -> BODY
            e(u, v, 0.32, -0.45, 0.28) || s(u, v, 0.25, -0.3, 0.15, 0.1, 0.2) || e(u, v, 0.0, 0.3, 0.7, 0.45) ||
                tri(u, v, -0.62, 0.1, -0.97, -0.15, -0.5, 0.4) -> GOLD
            else -> -1
        }
    }

    private val ladybug = an("Ladybug") { u, v ->
        val x = abs(u)
        when {
            e(x, v, 0.15, -0.78, 0.07) -> GOLD
            e(u, v, 0.0, -0.74, 0.36, 0.22) -> DARK
            x < 0.05 && v > -0.55 -> DARK
            e(x, v, 0.42, 0.0, 0.15) || e(x, v, 0.36, 0.5, 0.14) || e(x, v, 0.1, 0.2, 0.0) -> DARK
            e(u, v, 0.0, 0.15, 0.76, 0.8) -> PINK
            s(x, v, 0.74, -0.1, 0.97, -0.2, 0.05) || s(x, v, 0.74, 0.3, 0.97, 0.35, 0.05) -> DARK
            else -> -1
        }
    }

    private val mushroom = an("Mushroom") { u, v ->
        val cap = e(u, v, 0.0, -0.15, 0.93, 0.7) && v < 0.15
        when {
            v > 0.84 -> DARK
            e(u, v, -0.4, -0.3, 0.15, 0.12) || e(u, v, 0.3, -0.52, 0.15, 0.12) || e(u, v, 0.52, -0.12, 0.11, 0.09) -> GOLD
            cap -> PINK
            v in 0.15..0.26 && abs(u) < 0.85 -> DARK
            abs(u) < 0.3 + maxOf(0.0, v - 0.7) * 0.5 && v in 0.15..0.85 -> BODY
            else -> -1
        }
    }

    private val sun = an("Sun") { u, v ->
        val r = hypot(u, v)
        val t = turn(u, v)
        val ray = ((t * 12 + 0.5).toInt()) % 12
        when {
            e(u, v, -0.17, -0.1, 0.07) || e(u, v, 0.17, -0.1, 0.07) -> DARK
            v > 0.1 && abs(r - 0.27) < 0.045 && hypot(u, v - 0.0) > 0.0 && abs(u) < 0.3 -> DARK
            r < 0.52 -> GOLD
            r < 0.58 -> DARK
            r < 0.98 && cos(t * 2 * PI * 12) > 0.15 -> if (ray % 2 == 0) PINK else BODY
            else -> -1
        }
    }

    private val moon = an("Night Sky") { u, v ->
        val star = { cx: Double, cy: Double, rr: Double -> abs(u - cx) + abs(v - cy) < rr }
        when {
            hypot(u, v) > 0.97 -> -1
            star(0.55, -0.5, 0.2) || star(0.7, 0.2, 0.14) || star(0.15, 0.62, 0.12) || star(-0.55, -0.7, 0.12) -> PINK
            v > 0.62 + 0.08 * sin(u * 7) -> BODY
            e(u, v, -0.1, -0.05, 0.62) && !e(u, v, 0.18, -0.2, 0.5) -> GOLD
            else -> DARK
        }
    }

    private val cactus = an("Cactus") { u, v ->
        when {
            e(u, v, 0.0, -0.87, 0.15, 0.12) -> PINK
            v in 0.62..0.97 && abs(u) < 0.42 - (v - 0.62) * 0.2 -> GOLD
            s(u, v, 0.0, -0.7, 0.0, 0.62, 0.23) -> BODY
            s(u, v, -0.22, 0.12, -0.56, 0.12, 0.11) || s(u, v, -0.56, 0.12, -0.56, -0.36, 0.11) -> BODY
            s(u, v, 0.22, 0.34, 0.56, 0.34, 0.11) || s(u, v, 0.56, 0.34, 0.56, -0.14, 0.11) -> BODY
            else -> -1
        }
    }

    private val lion = an("Lion") { u, v ->
        val x = abs(u)
        val r = hypot(u, v)
        val mane = 0.82 + 0.15 * cos(turn(u, v) * 2 * PI * 12)
        when {
            e(x, v, 0.22, -0.08, 0.07) -> DARK
            tri(u, v, -0.12, 0.12, 0.12, 0.12, 0.0, 0.25) -> PINK
            s(u, v, 0.0, 0.25, 0.0, 0.34, 0.03) || s(x, v, 0.0, 0.34, 0.14, 0.4, 0.03) -> DARK
            e(x, v, 0.4, -0.5, 0.13) -> BODY
            e(u, v, 0.0, 0.06, 0.48, 0.5) -> BODY
            r < 0.7 -> GOLD
            r < mane -> DARK
            else -> -1
        }
    }

    private val frog = an("Frog") { u, v ->
        val x = abs(u)
        val c = 0.38 + 0.2 * (1 - (u / 0.78) * (u / 0.78))
        when {
            e(x, v, 0.45, -0.38, 0.09) -> DARK
            e(x, v, 0.45, -0.38, 0.18) -> GOLD
            abs(u) < 0.78 && abs(v - c) < 0.04 -> DARK
            e(x, v, 0.1, 0.08, 0.035) -> DARK
            e(x, v, 0.62, 0.58, 0.16, 0.1) -> PINK
            e(x, v, 0.45, -0.38, 0.27) -> BODY
            e(u, v, 0.0, 0.3, 0.93, 0.62) -> BODY
            else -> -1
        }
    }

    private val peacock = an("Peacock") { u, v ->
        val r = hypot(u, v - 0.45)
        val edge = 0.9 + 0.07 * cos(turn(u, v, 0.0, 0.45) * 2 * PI * 14)
        when {
            tri(u, v, -0.05, 0.28, 0.05, 0.28, 0.0, 0.36) -> GOLD
            e(u, v, 0.0, 0.34, 0.12, 0.13) || e(u, v, 0.0, 0.7, 0.2, 0.27) -> BODY
            v > 0.45 -> -1
            r < 0.36 -> DARK
            r < 0.6 -> GOLD
            r < 0.78 -> PINK
            r < edge -> DARK
            else -> -1
        }
    }

    private val dino = an("Dinosaur") { u, v ->
        when {
            e(u, v, 0.58, -0.5, 0.05) -> DARK
            e(u, v, 0.55, -0.45, 0.3, 0.25) || s(u, v, 0.42, -0.3, 0.2, 0.0, 0.18) -> BODY
            e(u, v, -0.05, 0.12, 0.55, 0.4) -> BODY
            tri(u, v, -0.5, 0.0, -0.97, 0.7, -0.4, 0.4) -> BODY
            s(u, v, -0.2, 0.4, -0.22, 0.92, 0.1) || s(u, v, 0.2, 0.4, 0.22, 0.92, 0.1) -> DARK
            tri(u, v, -0.25, -0.2, -0.1, -0.5, 0.05, -0.22) || tri(u, v, 0.05, -0.2, 0.2, -0.5, 0.35, -0.22) -> PINK
            else -> -1
        }
    }

    /** Hand-made gallery in the order it is shown. */
    val gallery: List<Animals.Animal> = listOf(
        cat, penguin, rocket, turtle, octopus, crab, snail, sailboat, tree, house, whale, duck,
        ladybug, mushroom, sun, moon, cactus, lion, frog, peacock, dino
    )

    // ---- endless procedural patterns -------------------------------------------------------

    private fun flower(i: Int): Animals.Animal {
        val p = 5 + (i * 5) % 13
        val twist = (i * 0.37) % 1.0
        val inner = 0.5 + 0.1 * (i % 3)
        val stripes = i % 2 == 0
        return an("Flower $p") { u, v ->
            val r = hypot(u, v)
            val a = turn(u, v) * 2 * PI
            val f = 0.52 + 0.46 * abs(cos(p * a / 2))
            val f2 = (0.52 + 0.46 * abs(cos(p * (a + twist) / 2))) * inner
            when {
                r < 0.16 -> DARK
                r < 0.27 -> GOLD
                r < f2 -> if (stripes) BODY else GOLD
                r < f -> PINK
                else -> -1
            }
        }
    }

    private fun mandala(i: Int): Animals.Animal {
        val sectors = 6 + i % 7
        val rings = 3 + (i / 7) % 2
        val shift = i % 3
        return an("Mandala $sectors") { u, v ->
            val r = hypot(u, v)
            val t = turn(u, v)
            val edge = 0.9 + 0.07 * cos(t * 2 * PI * sectors)
            when {
                r > edge -> -1
                r < 0.2 -> GOLD
                else -> {
                    val ring = floor((r - 0.2) / (edge - 0.2) * rings).toInt().coerceAtMost(rings - 1)
                    val sec = floor(t * sectors).toInt()
                    (ring * 2 + (sec + shift) % 2 + ring / 2) % 4
                }
            }
        }
    }

    private fun star(i: Int): Animals.Animal {
        val p = 5 + i % 7
        val sharp = 2 + (i / 7) % 3
        return an("Star $p") { u, v ->
            val r = hypot(u, v)
            val a = turn(u, v) * 2 * PI
            val f = 0.34 + 0.64 * Math.pow(abs(cos(p * a / 2)), sharp.toDouble())
            when {
                r > f -> -1
                r < 0.22 -> GOLD
                r > f - 0.1 -> DARK
                floor(turn(u, v) * p).toInt() % 2 == 0 -> PINK
                else -> BODY
            }
        }
    }

    private fun snowflake(i: Int): Animals.Animal {
        val arms = listOf(6, 8, 5)[i % 3]
        val branches = 2 + (i / 3) % 3
        val bl = 0.15 + 0.1 * (i / 9) + 0.012 * (i % 9)
        return an("Snowflake $arms") { u, v ->
            val r = hypot(u, v)
            val sector = 2 * PI / arms
            val a = atan2(v, u)
            var d = ((a % sector) + sector) % sector
            if (d > sector / 2) d -= sector
            val sx = r * cos(d); val tx = abs(r * sin(d))
            var branch = false
            for (b in 1..branches) {
                val at = 0.3 + b * (0.55 / branches)
                if (s(sx, tx, at, 0.0, at + bl, bl, 0.1)) branch = true
            }
            when {
                r < 0.2 -> GOLD
                r < 0.3 -> DARK
                sx > 0.84 && tx < 0.2 && r < 0.97 -> PINK
                tx < 0.12 && r < 0.97 -> BODY
                branch && r < 0.97 -> BODY
                else -> -1
            }
        }
    }

    private fun pinwheel(i: Int): Animals.Animal {
        val n = 3 + i % 6
        val twist = 0.5 + 0.15 * (i % 4)
        return an("Pinwheel $n") { u, v ->
            val r = hypot(u, v)
            if (r > 0.97) -1
            else if (r < 0.14) DARK
            else when (floor(((turn(u, v) * n + r * twist) % 1.0) * 4).toInt()) {
                0 -> PINK
                1 -> BODY
                2 -> GOLD
                else -> DARK
            }
        }
    }

    private fun gear(i: Int): Animals.Animal {
        val t = 7 + i
        return an("Gear $t") { u, v ->
            val r = hypot(u, v)
            val a = turn(u, v) * 2 * PI
            when {
                r < 0.25 -> GOLD
                r < 0.38 -> DARK
                r < 0.72 -> BODY
                r < 0.76 -> DARK
                r < 0.97 && cos(a * t) > 0.0 -> PINK
                else -> -1
            }
        }
    }

    private val families = listOf(::flower, ::mandala, ::star, ::snowflake, ::pinwheel, ::gear)

    /** Design for the k-th EXTREME level (0-based). Classic animals first, then the gallery, mixed with patterns. */
    fun pick(k: Int): Animals.Animal {
        val classic = Animals.classic
        if (k < classic.size) return classic[k]
        val j = k - classic.size
        // two gallery pieces, then one pattern
        val g = j / 3 * 2 + j % 3
        if (j % 3 != 2 && g < gallery.size) return gallery[g]
        // (family, k / 6) is unique for every k, so no two patterns share parameters
        val base = families[k % families.size](k / families.size)
        // rotate the three light colours so repeated pattern types also differ in colouring
        val rot = ((k / families.size) % 3 + (k / families.size) / 3) % 3
        val cyc = intArrayOf(BODY, PINK, GOLD)
        return Animals.Animal(base.name) { u, v ->
            val r = base.region(u, v)
            val at = cyc.indexOf(r)
            if (at < 0) r else cyc[(at + rot) % 3]
        }
    }
}
