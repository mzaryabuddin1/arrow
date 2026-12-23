package com.example.arrow

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignTest {
    private fun grid(k: Int, n: Int = 40) = IntArray(n * n) { i ->
        Motifs.pick(k).region(((i % n) + 0.5) / n * 2 - 1, ((i / n) + 0.5) / n * 2 - 1)
    }

    @Test
    fun everyExtremeLevelHasItsOwnPicture() {
        val count = 300 / 4
        val grids = (0 until count).map { grid(it) }
        val names = (0 until count).map { Motifs.pick(it).name }
        var pair = ""
        // recompute the true maximum
        var max = 0.0
        for (a in 0 until count) for (b in a + 1 until count) {
            val any = grids[a].indices.count { grids[a][it] >= 0 || grids[b][it] >= 0 }
            val same = grids[a].indices.count { grids[a][it] >= 0 && grids[a][it] == grids[b][it] } / any.toDouble()
            if (same > max) { max = same; pair = "${a + 1}/${b + 1}" }
        }
        val sb = StringBuilder("most similar pair: $pair = $max\n")
        for (k in 0 until count) {
            val filled = grids[k].count { it >= 0 }
            sb.append("\n#${k + 1} ${names[k]} filled=$filled\n")
            for (y in 0 until 40 step 2) {
                for (x in 0 until 40) sb.append(".#o+*"[grids[k][y * 40 + x] + 1])
                sb.append('\n')
            }
            assertTrue("design ${k + 1} (${names[k]}) is too small: $filled", filled > 350)
        }
        File("build/designs.txt").writeText(sb.toString())
        assertTrue("designs $pair are too alike ($max)", max < 0.9)
    }
}
