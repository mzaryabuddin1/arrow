package com.example.arrow

import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

data class Cell(val x: Int, val y: Int)

/** A snake-like arrow. [cells] run from tail to head; [dir] is the way the head points. */
class ArrowPiece(val id: Int, val cells: List<Cell>, val dir: Cell) {
    val head: Cell get() = cells.last()
}

class Level(
    val number: Int, val cols: Int, val rows: Int,
    val mask: BooleanArray, val name: String, val arrows: List<ArrowPiece>,
    /** colour region per cell, only for EXTREME levels */
    val regions: IntArray? = null
) {
    val extreme: Boolean get() = regions != null

    /** arrow id occupying each cell, or -1 */
    val owner = IntArray(cols * rows) { -1 }.also { o ->
        arrows.forEach { a -> a.cells.forEach { o[it.y * cols + it.x] = a.id } }
    }

    /** Cells the arrow would travel through when leaving the board. */
    fun ray(a: ArrowPiece): List<Cell> {
        val d = a.dir
        val out = ArrayList<Cell>()
        var x = a.head.x + d.x
        var y = a.head.y + d.y
        while (x in 0 until cols && y in 0 until rows) {
            out.add(Cell(x, y)); x += d.x; y += d.y
        }
        return out
    }
}

/** Silhouettes on a [-1,1]x[-1,1] canvas (v grows downward). */
object Shapes {
    class Shape(val name: String, val inside: (Double, Double) -> Boolean)

    private fun ell(u: Double, v: Double, cx: Double, cy: Double, a: Double, b: Double): Boolean {
        val du = (u - cx) / a; val dv = (v - cy) / b
        return du * du + dv * dv <= 1.0
    }

    private fun seg(u: Double, v: Double, x1: Double, y1: Double, x2: Double, y2: Double, w: Double): Boolean {
        val dx = x2 - x1; val dy = y2 - y1
        val t = (((u - x1) * dx + (v - y1) * dy) / (dx * dx + dy * dy)).coerceIn(0.0, 1.0)
        return hypot(u - (x1 + t * dx), v - (y1 + t * dy)) <= w
    }

    val all = listOf(
        Shape("Apple") { u, v ->
            val lobes = ell(u, v, -0.27, 0.15, 0.64, 0.7) || ell(u, v, 0.27, 0.15, 0.64, 0.7)
            (lobes && !ell(u, v, 0.0, -0.58, 0.13, 0.16)) ||
                (kotlin.math.abs(u) < 0.08 && v in -0.95..-0.4) || ell(u, v, 0.34, -0.78, 0.32, 0.12)
        },
        Shape("Bird") { u, v ->
            ell(u, v, -0.1, 0.15, 0.62, 0.4) || ell(u, v, 0.45, -0.2, 0.3, 0.3) || ell(u, v, 0.3, -0.05, 0.26, 0.3) ||
                (u in 0.7..0.99 && kotlin.math.abs(v + 0.2) < 0.2 * (0.99 - u) / 0.29) ||
                seg(u, v, -0.55, 0.1, -0.95, -0.25, 0.13) || seg(u, v, -0.55, 0.2, -0.95, 0.02, 0.12) ||
                seg(u, v, -0.15, 0.5, -0.15, 0.88, 0.08) || seg(u, v, 0.2, 0.5, 0.2, 0.88, 0.08) ||
                seg(u, v, -0.3, 0.9, -0.05, 0.9, 0.08) || seg(u, v, 0.05, 0.9, 0.3, 0.9, 0.08)
        },
        Shape("Pear") { u, v ->
            ell(u, v, 0.0, -0.25, 0.36, 0.4) || ell(u, v, 0.0, 0.34, 0.62, 0.6) || ell(u, v, 0.0, 0.02, 0.43, 0.45) ||
                seg(u, v, 0.0, -0.6, 0.1, -0.95, 0.09) || ell(u, v, 0.36, -0.8, 0.26, 0.1)
        },
        Shape("Cherry") { u, v ->
            ell(u, v, -0.46, 0.55, 0.46, 0.44) || ell(u, v, 0.46, 0.58, 0.44, 0.42) ||
                seg(u, v, -0.46, 0.15, 0.05, -0.85, 0.09) || seg(u, v, 0.46, 0.2, 0.05, -0.85, 0.09) ||
                ell(u, v, 0.35, -0.8, 0.4, 0.13)
        },
        Shape("Strawberry") { u, v ->
            val t = (v + 0.6) / 1.6
            val berry = t in 0.0..1.0 && kotlin.math.abs(u) <= 0.88 * (1 - t.pow(1.8)).pow(0.55)
            berry || ell(u, v, -0.32, -0.7, 0.24, 0.16) || ell(u, v, 0.0, -0.74, 0.2, 0.2) ||
                ell(u, v, 0.32, -0.7, 0.24, 0.16) || seg(u, v, 0.0, -0.8, 0.06, -0.98, 0.08)
        },
        Shape("Banana") { u, v ->
            (0..24).any { i ->
                val t = i / 24.0
                val th = Math.toRadians(15 + 150 * t)
                val r = 0.13 + 0.2 * kotlin.math.sin(Math.PI * t).pow(0.6)
                hypot(u - 0.85 * kotlin.math.cos(th), v - (-0.35 + 0.8 * kotlin.math.sin(th))) <= r
            }
        },
        Shape("Watermelon") { u, v -> ell(u, v, 0.0, -0.7, 0.97, 1.6) && v >= -0.7 },
        Shape("Orange") { u, v ->
            ell(u, v, 0.0, 0.1, 0.86, 0.86) || ell(u, v, 0.3, -0.88, 0.3, 0.1) || (kotlin.math.abs(u) < 0.09 && v in -0.95..-0.7)
        },
        Shape("Pineapple") { u, v ->
            ell(u, v, 0.0, 0.3, 0.52, 0.68) ||
                seg(u, v, 0.0, -0.4, -0.42, -0.95, 0.11) || seg(u, v, 0.0, -0.4, 0.0, -1.0, 0.11) ||
                seg(u, v, 0.0, -0.4, 0.42, -0.95, 0.11)
        }
    )
}

object LevelGenerator {
    private val DIRS = listOf(Cell(1, 0), Cell(-1, 0), Cell(0, 1), Cell(0, -1))

    private class Spec(
        val cols: Int, val rows: Int, val mask: BooleanArray, val name: String, val regions: IntArray? = null
    ) {
        /** arrows never cross from one colour region into another */
        fun group(i: Int) = regions?.get(i) ?: 0
    }

    /** Three normal levels, then an extreme one. */
    fun isExtreme(n: Int) = n % 4 == 0

    private fun extremeSpec(n: Int): Spec {
        val k = n / 4 - 1
        val animal = Animals.all[k % Animals.all.size]
        val cols = (46 + k).coerceAtMost(60)
        val rows = (cols * 0.95f).roundToInt()
        val regions = IntArray(cols * rows) { i ->
            animal.region(((i % cols) + 0.5) / cols * 2 - 1, ((i / cols) + 0.5) / rows * 2 - 1)
        }
        tidy(regions, cols, rows)
        return Spec(cols, rows, BooleanArray(cols * rows) { regions[it] >= 0 }, animal.name, regions)
    }

    /** Patches too small to hold a few arrows are absorbed by a neighbouring colour, or dropped. */
    private fun tidy(regions: IntArray, cols: Int, rows: Int) {
        fun near(i: Int) = DIRS.mapNotNull {
            val x = i % cols + it.x; val y = i / cols + it.y
            if (x in 0 until cols && y in 0 until rows) y * cols + x else null
        }
        repeat(4) {
            val seen = BooleanArray(regions.size)
            for (s in regions.indices) {
                if (seen[s] || regions[s] < 0) continue
                val comp = arrayListOf(s); seen[s] = true
                var j = 0
                while (j < comp.size) {
                    for (nb in near(comp[j])) if (!seen[nb] && regions[nb] == regions[s]) { seen[nb] = true; comp.add(nb) }
                    j++
                }
                if (comp.size >= 8) continue
                val other = comp.flatMap { near(it) }.firstOrNull { regions[it] >= 0 && regions[it] != regions[s] }
                comp.forEach { regions[it] = if (other == null) -1 else regions[other] }
            }
        }
    }

    private fun spec(n: Int): Spec {
        fun rect(cols: Int, rows: Int) = Spec(cols, rows, BooleanArray(cols * rows) { true }, "Maze")
        if (isExtreme(n)) return extremeSpec(n)
        if (n <= 6) {
            val c = 4 + (n - 1) / 2
            return rect(c, (c * 1.3f).roundToInt())
        }
        if (n >= 16 && n % 8 == 0) {
            val c = (9 + (n - 7) / 10).coerceAtMost(14)
            return rect(c, (c * 1.6f).roundToInt())
        }
        val idx = n - 7
        val shape = Shapes.all[idx % Shapes.all.size]
        val s = (16 + idx / 4).coerceAtMost(28)
        val mask = BooleanArray(s * s) { i ->
            val u = ((i % s) + 0.5) / s * 2 - 1
            val v = ((i / s) + 0.5) / s * 2 - 1
            shape.inside(u, v)
        }
        return Spec(s, s, mask, shape.name)
    }

    fun generate(n: Int): Level {
        val sp = spec(n)
        val maxLen = if (sp.regions != null) 10 else (3 + n / 3).coerceIn(4, 14)
        val minLen = if (n < 10 || sp.regions != null) 3 else 4
        fun level(r: Pair<BooleanArray, List<ArrowPiece>>) =
            Level(n, sp.cols, sp.rows, r.first, sp.name, r.second, sp.regions)
        for (seed in 0 until 100) {
            build(sp, minLen, maxLen, Random(n * 7919L + seed))?.let { return level(it) }
        }
        for (seed in 0 until 100) {
            build(sp, 1, 1, Random(n * 31L + seed))?.let { return level(it) }
        }
        return level(sp.mask to emptyList())
    }

    /**
     * 1) tile every mask cell with random winding paths (no gaps),
     * 2) peel pieces off from outside in, choosing a head end whose exit ray is clear.
     * When peeling gets stuck, only the cells still on the board are tiled again.
     * The peel order is a valid solution, so the level is always solvable.
     */
    private fun build(sp: Spec, minLen: Int, maxLen: Int, rnd: Random): Pair<BooleanArray, List<ArrowPiece>>? {
        val cols = sp.cols; val rows = sp.rows
        val mask = sp.mask.copyOf()
        val open = mask.copyOf() // cells still on the board
        var left = open.count { it }
        fun inB(x: Int, y: Int) = x in 0 until cols && y in 0 until rows
        val result = ArrayList<ArrowPiece>()

        fun clear(head: Cell, d: Cell): Boolean {
            var x = head.x + d.x; var y = head.y + d.y
            while (inB(x, y)) {
                if (open[y * cols + x]) return false
                x += d.x; y += d.y
            }
            return true
        }

        var first = true
        var stalls = 0
        while (left > 0) {
            if (stalls > 60) return null
            val pieces = tile(sp, open, minLen, maxLen, rnd)
            if (pieces.any { it.size < minLen }) {
                // on the first pass of an animal, scraps that fit no arrow are simply left empty
                if (!first || sp.regions == null) { stalls++; if (first) return null else continue }
                for (p in pieces) if (p.size < minLen) p.forEach { c ->
                    mask[c.y * cols + c.x] = false; open[c.y * cols + c.x] = false; left--
                }
                pieces.removeAll { it.size < minLen }
            }
            first = false

            val before = left
            var waiting: MutableList<List<Cell>> = pieces
            while (waiting.isNotEmpty()) {
                val cand = ArrayList<IntArray>() // piece, option
                for (p in waiting.indices) {
                    val c = waiting[p]
                    if (c.size == 1) {
                        for (i in DIRS.indices) if (clear(c[0], DIRS[i])) cand.add(intArrayOf(p, i))
                    } else {
                        val a = c[c.size - 1]; val b = c[c.size - 2]
                        if (clear(a, Cell(a.x - b.x, a.y - b.y))) cand.add(intArrayOf(p, 0))
                        val f = c[0]; val g = c[1]
                        if (clear(f, Cell(f.x - g.x, f.y - g.y))) cand.add(intArrayOf(p, 1))
                    }
                }
                if (cand.isEmpty()) break
                val (p, o) = cand[rnd.nextInt(cand.size)]
                val c = waiting[p]
                result.add(
                    when {
                        c.size == 1 -> ArrowPiece(result.size, c, DIRS[o])
                        o == 0 -> ArrowPiece(result.size, c, Cell(c.last().x - c[c.size - 2].x, c.last().y - c[c.size - 2].y))
                        else -> ArrowPiece(result.size, c.reversed(), Cell(c[0].x - c[1].x, c[0].y - c[1].y))
                    }
                )
                c.forEach { open[it.y * cols + it.x] = false }
                left -= c.size
                waiting.removeAt(p)
            }
            stalls = if (left == before) stalls + 1 else 0
        }
        return mask to result
    }

    /** Covers the open cells with winding paths. */
    private fun tile(sp: Spec, open: BooleanArray, minLen: Int, maxLen: Int, rnd: Random): MutableList<List<Cell>> {
        val cols = sp.cols; val rows = sp.rows
        val pieceOf = IntArray(cols * rows) { -1 }
        val pieces = ArrayList<List<Cell>>()
        fun inB(x: Int, y: Int) = x in 0 until cols && y in 0 until rows

        for (s in (0 until cols * rows).filter { open[it] }.shuffled(rnd)) {
            if (pieceOf[s] != -1) continue
            val target = if (maxLen <= 1) 1 else minLen + rnd.nextInt(maxLen - minLen + 1)
            val path = arrayListOf(Cell(s % cols, s / cols))
            pieceOf[s] = pieces.size
            var last: Cell? = null
            while (path.size < target) {
                val cur = path.last()
                val opts = DIRS.filter {
                    val nx = cur.x + it.x; val ny = cur.y + it.y
                    inB(nx, ny) && open[ny * cols + nx] && pieceOf[ny * cols + nx] == -1 &&
                        sp.group(ny * cols + nx) == sp.group(s)
                }
                if (opts.isEmpty()) break
                val straight = last?.let { l -> opts.firstOrNull { it == l } }
                val d = if (straight != null && rnd.nextInt(100) < 50) straight else opts[rnd.nextInt(opts.size)]
                val nc = Cell(cur.x + d.x, cur.y + d.y)
                pieceOf[nc.y * cols + nc.x] = pieces.size
                path.add(nc); last = d
            }
            pieces.add(path)
        }
        if (minLen <= 1) return pieces

        // merge too-short pieces into neighbours so no arrow is tiny
        val skip = HashSet<Cell>()
        var guard = 0
        while (guard++ < 4000) {
            val si = pieces.indexOfFirst { it.isNotEmpty() && it.size < minLen && it[0] !in skip }
            if (si < 0) break
            val a = pieces[si]
            var bestScore = a.size
            var best: Triple<Int, List<Cell>, List<Cell>>? = null
            for (e in listOf(a.first(), a.last()).distinct()) {
                val aToE = if (e == a.last()) a else a.reversed()
                val aFromE = aToE.reversed()
                for (d in DIRS) {
                    val nx = e.x + d.x; val ny = e.y + d.y
                    if (!inB(nx, ny) || !open[ny * cols + nx]) continue
                    val bi = pieceOf[ny * cols + nx]
                    if (bi == si || bi < 0 || sp.group(ny * cols + nx) != sp.group(e.y * cols + e.x)) continue
                    val b = pieces[bi]
                    val i = b.indexOf(Cell(nx, ny))
                    val opts = listOf(
                        (aToE + b.subList(i, b.size)) to b.subList(0, i).toList(),
                        (b.subList(0, i + 1) + aFromE) to b.subList(i + 1, b.size).toList()
                    )
                    for ((p1, p2) in opts) {
                        val score = if (p2.isEmpty()) p1.size else minOf(p1.size, p2.size)
                        if (score > bestScore || (score == bestScore && best != null && rnd.nextBoolean())) {
                            bestScore = score; best = Triple(bi, p1, p2)
                        }
                    }
                }
            }
            if (best == null) { skip.add(a[0]); continue }
            pieces[best.first] = best.second
            pieces[si] = best.third
            best.second.forEach { pieceOf[it.y * cols + it.x] = best.first }
            best.third.forEach { pieceOf[it.y * cols + it.x] = si }
        }
        pieces.removeAll { it.isEmpty() }
        return pieces
    }
}
