package com.example.arrow

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

const val TOTAL_LEVELS = 300

@Composable
fun ArrowApp() {
    val ctx = LocalContext.current
    val progress = remember { Progress(ctx) }
    var cleared by remember { mutableIntStateOf(progress.cleared) }
    var screen by rememberSaveable { mutableStateOf("home") }
    var levelNo by rememberSaveable { mutableIntStateOf(1) }

    BackHandler(enabled = screen != "home") { screen = "home" }

    Box(Modifier.fillMaxSize().background(Color.White).systemBarsPadding()) {
        when (screen) {
            "home" -> HomeScreen(
                next = (cleared + 1).coerceAtMost(TOTAL_LEVELS),
                onPlay = { levelNo = (cleared + 1).coerceAtMost(TOTAL_LEVELS); screen = "game" },
                onLevels = { screen = "levels" }
            )
            "levels" -> LevelSelect(cleared, onBack = { screen = "home" }) { levelNo = it; screen = "game" }
            else -> GameScreen(
                levelNo,
                onCleared = { cleared = progress.markCleared(it) },
                onNext = { if (levelNo < TOTAL_LEVELS) levelNo++ else screen = "levels" },
                onExit = { screen = "home" }
            )
        }
    }
}

@Composable
fun Drop(filled: Boolean, size: Int = 32) {
    Canvas(Modifier.size(size.dp)) {
        val w = this.size.width * 0.42f; val cx = this.size.width / 2f
        val top = this.size.height * 0.04f; val bot = this.size.height * 0.96f
        val p = Path().apply {
            moveTo(cx, top)
            cubicTo(cx + w * 0.9f, top + (bot - top) * 0.55f, cx + w * 1.1f, bot, cx, bot)
            cubicTo(cx - w * 1.1f, bot, cx - w * 0.9f, top + (bot - top) * 0.55f, cx, top)
            close()
        }
        if (filled) {
            drawPath(p, Brush.verticalGradient(listOf(Color(0xFF9BE4FF), DropBlue, Color(0xFF1B7CE0))))
            drawCircle(Color.White.copy(alpha = .75f), this.size.width * 0.07f, Offset(cx - w * 0.3f, bot - (bot - top) * 0.3f))
        } else drawPath(p, Color(0xFFE0E4F2))
    }
}

@Composable
fun CircleButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(Lavender).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, color = LavenderDark, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun BigButton(text: String, filled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        Modifier.fillMaxWidth().height(60.dp)
            .then(if (filled) Modifier.shadow(10.dp, shape, spotColor = Pink) else Modifier)
            .clip(shape)
            .then(if (filled) Modifier.background(PillBrush) else Modifier.border(2.dp, Navy, shape))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, color = if (filled) Color.White else Navy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
}

@Composable
fun HomeScreen(next: Int, onPlay: () -> Unit, onLevels: () -> Unit) {
    val preview = remember { LevelGenerator.generate(7) }
    val bob by rememberInfiniteTransition(label = "b").animateFloat(
        0.96f, 1.05f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(12.dp))
        Text(
            "ARROWS", fontSize = 54.sp, fontWeight = FontWeight.Black, modifier = Modifier.scale(bob),
            style = TextStyle(brush = Brush.horizontalGradient(listOf(Yellow, Pink, Cyan)), fontSize = 54.sp, fontWeight = FontWeight.Black)
        )
        Text("SLIDE · ESCAPE · DON'T CRASH", color = Navy.copy(alpha = .6f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(MAX_LIVES) { Drop(true, 36) } }
        Canvas(Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp)) { drawStaticBoard(preview) }
        BigButton("▶  PLAY · LEVEL $next", onClick = onPlay)
        Spacer(Modifier.height(14.dp))
        BigButton("LEVELS", filled = false, onClick = onLevels)
    }
}

@Composable
fun LevelSelect(cleared: Int, onBack: () -> Unit, onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleButton("◀", onBack)
            Spacer(Modifier.weight(1f))
            Text("LEVELS  $cleared/$TOTAL_LEVELS", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f)); Spacer(Modifier.width(46.dp))
        }
        LazyVerticalGrid(
            GridCells.Fixed(5), verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items((1..TOTAL_LEVELS).toList()) { n ->
                val done = n <= cleared; val cur = n == cleared + 1; val locked = n > cleared + 1
                val extreme = LevelGenerator.isExtreme(n)
                Box(
                    Modifier.aspectRatio(1f).clip(CircleShape)
                        .then(
                            when {
                                done -> Modifier.background(Lavender)
                                cur -> Modifier.background(PillBrush)
                                else -> Modifier.background(Color(0xFFF1F2F8))
                            }
                        )
                        .then(if (extreme) Modifier.border(3.dp, Danger, CircleShape) else Modifier)
                        .clickable(enabled = !locked) { onPick(n) },
                    contentAlignment = Alignment.Center
                ) {
                    if (locked) Text(if (extreme) "🔥" else "🔒", fontSize = 16.sp)
                    else Text("$n", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = if (cur) Color.White else Navy)
                }
            }
        }
    }
}

private fun clampPan(p: Offset, s: Float, w: Float, h: Float) =
    Offset(p.x.coerceIn(w * (1 - s), 0f), p.y.coerceIn(h * (1 - s), 0f))

@Composable
fun GameScreen(levelNo: Int, onCleared: (Int) -> Unit, onNext: () -> Unit, onExit: () -> Unit) {
    val ctx = LocalContext.current
    val level = remember(levelNo) { LevelGenerator.generate(levelNo) }
    var attempt by remember(levelNo) { mutableIntStateOf(0) }
    val session = remember(level, attempt) { GameSession(level) }
    val scope = rememberCoroutineScope()
    var zoom by remember(session) { mutableFloatStateOf(1f) }
    var pan by remember(session) { mutableStateOf(Offset.Zero) }
    var preview by remember(session) { mutableIntStateOf(-1) }

    LaunchedEffect(session.won) {
        if (session.won) { onCleared(levelNo); vibrateWin(ctx) }
    }
    LaunchedEffect(session.hint) {
        if (session.hint >= 0) { kotlinx.coroutines.delay(1800); session.hint = -1 }
    }
    val pulse by rememberInfiniteTransition(label = "p").animateFloat(
        0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse"
    )

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircleButton("◀", onExit)
                Spacer(Modifier.width(10.dp))
                CircleButton("↻") { attempt++ }
                Spacer(Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(20.dp)).background(PillBrush).padding(horizontal = 18.dp, vertical = 6.dp)) {
                    Text("LEVEL $levelNo", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.weight(1f))
                CircleButton("💡") { session.hint = session.findFree() }
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) { repeat(MAX_LIVES) { Drop(it < session.lives, 34) } }
            Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().height(2.dp).background(Color(0xFFEEF0F8)))
            if (level.extreme) Text(
                "🔥 EXTREME · ${level.name.uppercase()} · pinch to zoom",
                color = Danger, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (levelNo <= 2) Text(
                "Tap an arrow to slide it out. If something is in its way, you lose a drop!",
                color = Navy.copy(alpha = .65f), fontSize = 14.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp)
            )
            Box(Modifier.weight(1f).fillMaxWidth().padding(10.dp).clip(RoundedCornerShape(26.dp)).background(PanelBg)) {
                Canvas(
                    Modifier.fillMaxSize().padding(6.dp)
                        .pointerInput(session) {
                            detectTransformGestures { centroid, p, z, _ ->
                                val ns = (zoom * z).coerceIn(1f, maxOf(6f, level.cols / 5f))
                                val k = ns / zoom
                                pan = clampPan(centroid - (centroid - pan) * k + p, ns, size.width.toFloat(), size.height.toFloat())
                                zoom = ns
                            }
                        }
                        .pointerInput(session) {
                            fun hit(off: Offset): Int {
                                val m = metrics(Size(size.width.toFloat(), size.height.toFloat()), level)
                                val q = (off - pan) / zoom
                                var best = -1; var bd = m.cs * 0.62f
                                for (a in level.arrows) {
                                    if (session.states[a.id] != 0) continue
                                    for (c in a.cells) {
                                        val p = m.center(c)
                                        val d = hypot(p.x - q.x, p.y - q.y)
                                        if (d < bd) { bd = d; best = a.id }
                                    }
                                }
                                return best
                            }
                            detectTapGestures(
                                // holding an arrow previews its path; releasing never counts as a tap
                                onLongPress = {},
                                onPress = { off ->
                                    val id = hit(off)
                                    val job = if (id >= 0) scope.launch {
                                        kotlinx.coroutines.delay(220)
                                        preview = id
                                        vibrateRight(ctx)
                                    } else null
                                    tryAwaitRelease()
                                    job?.cancel()
                                    preview = -1
                                },
                                onTap = { off ->
                                    val best = hit(off)
                                    if (best >= 0) when (session.tap(scope, best)) {
                                        1 -> vibrateRight(ctx)
                                        2 -> vibrateWrong(ctx)
                                    }
                                }
                            )
                        }
                ) {
                    val m = metrics(size, level)
                    withTransform({
                        translate(pan.x, pan.y)
                        scale(zoom, zoom, Offset.Zero)
                    }) {
                        val order = level.arrows.sortedBy { session.states[it.id] }
                        val pv = if (preview >= 0 && session.states[preview] == 0) level.arrows[preview] else null
                        val pvRay = pv?.let { level.ray(it) } ?: emptyList()
                        if (pv != null) {
                            // plain light-grey guide, drawn under the arrows so none changes colour from the head to past the board edge
                            val dir = Offset(pv.dir.x.toFloat(), pv.dir.y.toFloat())
                            val head = m.center(pv.head)
                            drawLine(
                                Color.Black.copy(alpha = 0.28f), head, head + dir * (m.cs * (pvRay.size + 3)),
                                strokeWidth = maxOf(m.cs * 0.1f, 3f), cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                        for (a in order) {
                            if (session.states[a.id] == 2) continue
                            val sh = session.shake[a.id].value
                            val flash = 1f - sh
                            val base = arrowColor(level, a)
                            var color = lerp(base, Danger, flash)
                            if (session.hint == a.id) color = lerp(base, HintBlue, pulse)
                            val d = a.dir
                            val off = sin(sh * PI.toFloat() * 6f) * m.cs * 0.09f * flash
                            drawArrow(level, a, m, session.slide[a.id].value, color, Offset(d.x * off, d.y * off))
                        }
                    }
                }
            }
        }
        if (session.won) {
            EndDialog("LEVEL CLEARED!", "Awesome! 🎉", "NEXT LEVEL", onNext, "MENU", onExit)
            Confetti()
        }
        if (session.lost) EndDialog("OUT OF DROPS", "Don't give up!", "RETRY", { attempt++ }, "MENU", onExit)
    }
}

@Composable
fun Confetti() {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(2600, easing = LinearEasing)) }
    val parts = remember {
        val r = Random(5)
        List(90) { Triple(r.nextFloat(), r.nextFloat() * 0.35f, ConfettiColors[r.nextInt(ConfettiColors.size)]) to r.nextFloat() * 2f - 1f }
    }
    Canvas(Modifier.fillMaxSize()) {
        parts.forEach { (p, drift) ->
            val (x0, delay, col) = p
            val tt = ((t.value - delay) / (1f - delay)).coerceIn(0f, 1f)
            if (tt in 0.001f..0.999f) {
                val x = x0 * size.width + drift * size.width * 0.12f * tt + sin(tt * 12f + x0 * 9f) * 14f
                val y = -30f + (size.height + 60f) * tt * tt * 0.6f + tt * size.height * 0.5f
                drawCircle(col, 7f + x0 * 6f, Offset(x, y))
            }
        }
    }
}

@Composable
fun EndDialog(title: String, sub: String, primary: String, onPrimary: () -> Unit, secondary: String, onSecondary: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color(0x990B0F22)).clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(32.dp).clip(RoundedCornerShape(32.dp)).background(Color.White).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                title, fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                style = TextStyle(brush = Brush.horizontalGradient(listOf(Yellow, Pink)), fontSize = 28.sp, fontWeight = FontWeight.Black)
            )
            Text(sub, color = Navy.copy(alpha = .7f), fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            BigButton(primary, onClick = onPrimary)
            BigButton(secondary, filled = false, onClick = onSecondary)
        }
    }
}
