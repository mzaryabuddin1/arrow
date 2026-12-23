package com.example.arrow

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sqrt

val Navy = Color(0xFF141B34)
val Lavender = Color(0xFFD0D5F5)
val LavenderDark = Color(0xFF4A5390)
val PanelBg = Color(0xFFF5F6FB)
val Pink = Color(0xFFFF4D8D)
val Orange = Color(0xFFFF9A3D)
val Yellow = Color(0xFFFFC21C)
val Cyan = Color(0xFF2EC4D6)
val DropBlue = Color(0xFF38C6FF)
val Danger = Color(0xFFFF3B4E)
val HintBlue = Color(0xFF3FB6F5)
val ConfettiColors = listOf(Pink, Yellow, Cyan, Color(0xFF7CD65B), Orange, Color(0xFF5B8CFF), Color(0xFFC77DFF))

/** slate body, navy detail, pink, gold */
/** Each EXTREME level gets its own colour scheme: body, outline, accent, highlight. */
private val Palettes = listOf(
    listOf(Color(0xFF7F8BB0), Navy, Color(0xFFFF6B81), Color(0xFFF29A27)),
    listOf(Color(0xFF2BB3A3), Navy, Color(0xFFFF8A5B), Color(0xFFE5B523)),
    listOf(Color(0xFF8E7CC3), Color(0xFF2A2D6B), Color(0xFFE0559B), Color(0xFF8FBF2C)),
    listOf(Color(0xFF4FAF6D), Color(0xFF1F3B2E), Color(0xFFE4572E), Color(0xFFE9A92E)),
    listOf(Color(0xFF4FA3E0), Color(0xFF14305A), Color(0xFFFF8F3F), Color(0xFFF277A8)),
    listOf(Color(0xFFA67C52), Color(0xFF3B2A20), Color(0xFFD1495B), Color(0xFF2A9D8F))
)

fun arrowColor(level: Level, a: ArrowPiece): Color {
    val pal = Palettes[((level.number / 4 - 1) * 5).coerceAtLeast(0) % Palettes.size]
    return level.regions?.let { pal[it[a.head.y * level.cols + a.head.x]] } ?: Navy
}

class Metrics(val cs: Float, val ox: Float, val oy: Float) {
    fun center(c: Cell) = Offset(ox + (c.x + 0.5f) * cs, oy + (c.y + 0.5f) * cs)
}

fun metrics(size: Size, level: Level): Metrics {
    val cs = min(size.width / (level.cols + 0.6f), size.height / (level.rows + 0.6f))
    return Metrics(cs, (size.width - level.cols * cs) / 2f, (size.height - level.rows * cs) / 2f)
}

fun DrawScope.drawDots(level: Level, m: Metrics) {
    for (y in 0 until level.rows) for (x in 0 until level.cols)
        if (level.mask[y * level.cols + x]) drawCircle(Color(0x33141B34), m.cs * 0.06f, m.center(Cell(x, y)))
}

fun DrawScope.drawArrow(
    level: Level, a: ArrowPiece, m: Metrics, slideCells: Float, color: Color, shift: Offset = Offset.Zero
) {
    val cs = m.cs
    val pts = ArrayList<Offset>()
    a.cells.forEach { pts.add(m.center(it) + shift) }
    val d = a.dir
    // the exit path is only needed once the arrow starts moving
    val ext = if (slideCells == 0f) 0 else level.ray(a).size + a.cells.size + 1
    val h = pts.last()
    for (j in 1..ext) pts.add(Offset(h.x + d.x * cs * j, h.y + d.y * cs * j))

    fun at(s: Float): Offset {
        val i = floor(s).toInt().coerceIn(0, pts.size - 2)
        val t = s - i
        return Offset(pts[i].x + (pts[i + 1].x - pts[i].x) * t, pts[i].y + (pts[i + 1].y - pts[i].y) * t)
    }

    val s0 = slideCells
    val s1 = s0 + (a.cells.size - 1)
    val path = Path()
    val start = at(s0)
    path.moveTo(start.x, start.y)
    for (i in ceil(s0 + 0.0001f).toInt()..floor(s1 - 0.0001f).toInt()) {
        if (i in pts.indices) path.lineTo(pts[i].x, pts[i].y)
    }
    val end = at(s1)
    path.lineTo(end.x, end.y)
    drawPath(path, color, style = Stroke(cs * 0.17f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // arrow head direction: single cells use the arrow's own direction
    var dx = d.x.toFloat(); var dy = d.y.toFloat()
    if (a.cells.size > 1) {
        val si = floor(s1 - 0.0001f).toInt().coerceIn(0, pts.size - 2)
        dx = pts[si + 1].x - pts[si].x; dy = pts[si + 1].y - pts[si].y
        val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        dx /= len; dy /= len
    }
    val px = -dy; val py = dx
    val tri = Path().apply {
        moveTo(end.x + dx * cs * 0.42f, end.y + dy * cs * 0.42f)
        lineTo(end.x - dx * cs * 0.02f + px * cs * 0.25f, end.y - dy * cs * 0.02f + py * cs * 0.25f)
        lineTo(end.x - dx * cs * 0.02f - px * cs * 0.25f, end.y - dy * cs * 0.02f - py * cs * 0.25f)
        close()
    }
    drawPath(tri, color)
}

fun DrawScope.drawStaticBoard(level: Level) {
    val m = metrics(size, level)
    level.arrows.forEach { drawArrow(level, it, m, 0f, arrowColor(level, it)) }
}

val PillBrush = Brush.horizontalGradient(listOf(Pink, Orange))
