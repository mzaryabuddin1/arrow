package com.example.arrow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LevelTest {
    @Test
    fun levelsAreFullAndSolvable() {
        val out = StringBuilder()
        var shortCount = 0; var total = 0; var minSeen = 99
        val t0 = System.currentTimeMillis()
        var slowest = 0L
        for (n in 1..300) {
            val s0 = System.currentTimeMillis()
            val lv = LevelGenerator.generate(n)
            val took = System.currentTimeMillis() - s0
            slowest = maxOf(slowest, took)
            if (lv.extreme && n <= 20) {
                out.append("EXTREME $n ${lv.name} ${lv.cols}x${lv.rows} arrows=${lv.arrows.size} cells=${lv.mask.count { it }} ms=$took\n")
                for (y in 0 until lv.rows) {
                    for (x in 0 until lv.cols) out.append(if (lv.mask[y * lv.cols + x]) "${lv.regions!![y * lv.cols + x]}" else " ")
                    out.append("\n")
                }
            }
            val maskCount = lv.mask.count { it }
            val covered = lv.arrows.sumOf { it.cells.size }
            assertEquals("level $n coverage", maskCount, covered)
            assertTrue("level $n has arrows", lv.arrows.isNotEmpty())
            if (lv.arrows.any { it.cells.size < 3 }) out.append("level $n short: ${lv.arrows.count { it.cells.size < 3 }}/${lv.arrows.size} ${lv.name}\n")
            shortCount += lv.arrows.count { it.cells.size < 3 }; total += lv.arrows.size; minSeen = minOf(minSeen, lv.arrows.minOf { it.cells.size })
            val gone = BooleanArray(lv.arrows.size)
            var progress = true
            while (progress) {
                progress = false
                for (a in lv.arrows) if (!gone[a.id]) {
                    val blocked = lv.ray(a).any { c -> val o = lv.owner[c.y * lv.cols + c.x]; o != -1 && !gone[o] }
                    if (!blocked) { gone[a.id] = true; progress = true }
                }
            }
            assertTrue("level $n solvable", gone.all { it })
            if (n in listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16)) {
                out.append("Level $n ${lv.name} ${lv.cols}x${lv.rows} arrows=${lv.arrows.size}\n")
                for (y in 0 until lv.rows) {
                    for (x in 0 until lv.cols) out.append(if (lv.mask[y * lv.cols + x]) "# " else ". ")
                    out.append("\n")
                }
            }
        }
        out.append("slowest=$slowest ")
        out.append("short=$shortCount total=$total min=$minSeen\n")
        File("build/levels.txt").writeText(out.toString())
        assertEquals("short arrows", 0, shortCount)
        out.append("ms=${System.currentTimeMillis() - t0}\n")
        File("build/levels.txt").writeText(out.toString())
    }
}
