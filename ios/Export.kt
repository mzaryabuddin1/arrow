import com.example.arrow.LevelGenerator

// One JSON record per level. Each piece stores palette index, direction and tail-to-head cell indices.
fun main() {
    for (n in 1..300) {
        val level = LevelGenerator.generate(n)
        check(level.arrows.isNotEmpty())
        val pieces = level.arrows.joinToString(",") { a ->
            val color = level.regions?.get(a.head.y * level.cols + a.head.x) ?: 1
            val cells = a.cells.joinToString(",") { (it.y * level.cols + it.x).toString() }
            "[$color,${a.dir.x},${a.dir.y},$cells]"
        }
        println("""{"name":"${level.name}","cols":${level.cols},"rows":${level.rows},"pieces":[$pieces]}""")
    }
}
