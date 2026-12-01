package com.r1n1os.adventandroidcalendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.cos
import kotlin.math.sin

// ---------- Data ----------

/** Declared in drawing order (later items are painted on top). */
enum class Acc {
    WINGS, BUTTONS, GARLAND, WREATH, SNOWFLAKE, SCARF, BEARD, BELL, GIFT, STOCKING, CANDY_CANE,
    EARMUFFS, RED_NOSE, CARROT, SUNGLASSES, ANTLERS, ELF_HAT, SANTA_HAT, TOP_HAT, TREE, STAR, HALO, BOW
}

enum class Tone(val body: Color, val eye: Color) {
    GREEN(Color(0xFF3DDC84), Color.White),
    WHITE(Color(0xFFF5F5F5), Color(0xFF263238)),
    BROWN(Color(0xFFB5651D), Color.White),
    GOLD(Color(0xFFFFC107), Color(0xFF263238)),
    RED(Color(0xFFE53935), Color.White),
    ICE(Color(0xFF81D4FA), Color(0xFF263238)),
}

data class Droid(val day: Int, val name: String, val blurb: String, val tone: Tone, val acc: List<Acc>)

val droids = listOf(
    Droid(1, "Santa Droid", "Checking his list. Twice.", Tone.GREEN, listOf(Acc.SANTA_HAT, Acc.BEARD)),
    Droid(2, "Elf Droid", "Workshop shift starts now.", Tone.GREEN, listOf(Acc.ELF_HAT, Acc.BELL)),
    Droid(3, "Rudolph Droid", "Nose on. Fog? No problem.", Tone.GREEN, listOf(Acc.ANTLERS, Acc.RED_NOSE)),
    Droid(4, "Snow Droid", "Built in one afternoon.", Tone.WHITE, listOf(Acc.TOP_HAT, Acc.CARROT, Acc.BUTTONS)),
    Droid(5, "Gingerbread Droid", "Freshly baked, lightly iced.", Tone.BROWN, listOf(Acc.BUTTONS, Acc.BOW)),
    Droid(6, "Cozy Droid", "Earmuffs and a long scarf.", Tone.GREEN, listOf(Acc.EARMUFFS, Acc.SCARF)),
    Droid(7, "Candy Cane Droid", "Peppermint powered.", Tone.GREEN, listOf(Acc.CANDY_CANE, Acc.SANTA_HAT)),
    Droid(8, "Present Droid", "Please do not shake.", Tone.GREEN, listOf(Acc.GIFT, Acc.BOW)),
    Droid(9, "Star Droid", "Shines on top of everything.", Tone.GOLD, listOf(Acc.STAR)),
    Droid(10, "Tree Droid", "Fully decorated.", Tone.GREEN, listOf(Acc.TREE, Acc.GARLAND)),
    Droid(11, "Angel Droid", "Watching over the code.", Tone.WHITE, listOf(Acc.HALO, Acc.WINGS)),
    Droid(12, "Frosty Droid", "Cooler than the rest.", Tone.ICE, listOf(Acc.SNOWFLAKE, Acc.EARMUFFS)),
    Droid(13, "Jingle Droid", "Hears a bell? That's me.", Tone.GOLD, listOf(Acc.BELL, Acc.ELF_HAT)),
    Droid(14, "Stocking Droid", "Hung by the chimney with care.", Tone.RED, listOf(Acc.STOCKING, Acc.ELF_HAT)),
    Droid(15, "Wreath Droid", "Welcome to the front door.", Tone.GREEN, listOf(Acc.WREATH, Acc.BOW)),
    Droid(16, "Light Droid", "Blinking in four colors.", Tone.GREEN, listOf(Acc.GARLAND, Acc.STAR)),
    Droid(17, "Cool Yule Droid", "Santa hat, shades on.", Tone.ICE, listOf(Acc.SUNGLASSES, Acc.SANTA_HAT)),
    Droid(18, "Nutcracker Droid", "Standing guard all season.", Tone.RED, listOf(Acc.TOP_HAT, Acc.BUTTONS)),
    Droid(19, "Polar Droid", "Arctic style, carrot included.", Tone.WHITE, listOf(Acc.EARMUFFS, Acc.SCARF, Acc.CARROT)),
    Droid(20, "Winter Droid", "Top hat, red scarf.", Tone.ICE, listOf(Acc.SCARF, Acc.TOP_HAT)),
    Droid(21, "Golden Droid", "Antlers and a golden gift.", Tone.GOLD, listOf(Acc.ANTLERS, Acc.GIFT)),
    Droid(22, "Reindeer Droid", "Leads the sleigh.", Tone.BROWN, listOf(Acc.ANTLERS, Acc.RED_NOSE, Acc.SCARF)),
    Droid(23, "Sparkle Droid", "Snowflakes and a star.", Tone.ICE, listOf(Acc.SNOWFLAKE, Acc.STAR)),
    Droid(24, "Christmas Eve Droid", "Ready for the big night.", Tone.GREEN, listOf(Acc.SANTA_HAT, Acc.BEARD, Acc.SCARF, Acc.GIFT)),
)

// ---------- Drawing (100 x 100 logical units) ----------

/** Draws a Christmas Android figure. Pass [silhouette] to draw only a flat shape in that color. */
@Composable
fun DroidArt(droid: Droid, modifier: Modifier = Modifier, silhouette: Color? = null) {
    Canvas(modifier.aspectRatio(1f)) {
        val s = size.minDimension / 100f
        scale(s, s, pivot = Offset.Zero) { drawDroid(droid, silhouette) }
    }
}

private val RED = Color(0xFFD32F2F)
private val DARK_GREEN = Color(0xFF1B5E20)
private val GOLD = Color(0xFFFFD54F)
private val INK = Color(0xFF263238)

private fun starPath(cx: Float, cy: Float, r: Float): Path {
    val p = Path()
    for (i in 0 until 10) {
        val rad = if (i % 2 == 0) r else r * 0.45f
        val a = -Math.PI / 2 + i * Math.PI / 5
        val x = cx + (rad * cos(a)).toFloat()
        val y = cy + (rad * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

private fun triangle(a: Offset, b: Offset, c: Offset) = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
}

private fun DrawScope.drawDroid(d: Droid, silhouette: Color?) {
    val body = silhouette ?: d.tone.body
    val acc = if (silhouette != null) emptySet() else d.acc.toSet()

    if (Acc.WINGS in acc) {
        val wing = Color(0xFFFFF9C4)
        drawOval(wing, Offset(8f, 36f), Size(20f, 32f))
        drawOval(wing, Offset(72f, 36f), Size(20f, 32f))
    }

    // antennae
    drawLine(body, Offset(40f, 20f), Offset(35f, 9f), 1.8f, StrokeCap.Round)
    drawLine(body, Offset(60f, 20f), Offset(65f, 9f), 1.8f, StrokeCap.Round)
    // legs, arms, torso, head
    drawRoundRect(body, Offset(37f, 68f), Size(9f, 18f), CornerRadius(4.5f))
    drawRoundRect(body, Offset(54f, 68f), Size(9f, 18f), CornerRadius(4.5f))
    drawRoundRect(body, Offset(21f, 42f), Size(7f, 26f), CornerRadius(3.5f))
    drawRoundRect(body, Offset(72f, 42f), Size(7f, 26f), CornerRadius(3.5f))
    drawRoundRect(body, Offset(30f, 41f), Size(40f, 33f), CornerRadius(5f))
    drawArc(body, 180f, 180f, true, Offset(30f, 18f), Size(40f, 40f))
    if (silhouette == null) {
        drawCircle(d.tone.eye, 2.3f, Offset(42f, 29f))
        drawCircle(d.tone.eye, 2.3f, Offset(58f, 29f))
    }

    for (a in Acc.values()) if (a in acc) drawAcc(a)
}

private fun DrawScope.drawAcc(a: Acc) {
    when (a) {
        Acc.WINGS -> Unit // drawn behind the body
        Acc.BUTTONS -> listOf(50f, 57f, 64f).forEach { drawCircle(INK, 2f, Offset(50f, it)) }
        Acc.GARLAND -> {
            val p = Path().apply { moveTo(30f, 46f); quadraticBezierTo(50f, 62f, 70f, 46f) }
            drawPath(p, Color(0xFF37474F), style = Stroke(1.5f))
            drawCircle(RED, 2.4f, Offset(36f, 50f))
            drawCircle(GOLD, 2.4f, Offset(45f, 53.5f))
            drawCircle(Color(0xFF40C4FF), 2.4f, Offset(55f, 53.5f))
            drawCircle(RED, 2.4f, Offset(64f, 50f))
        }
        Acc.WREATH -> {
            drawCircle(DARK_GREEN, 9f, Offset(50f, 58f), style = Stroke(4.5f))
            listOf(Offset(43f, 56f), Offset(57f, 56f), Offset(50f, 67f)).forEach { drawCircle(RED, 1.6f, it) }
            drawCircle(RED, 2.2f, Offset(50f, 49f))
        }
        Acc.SNOWFLAKE -> for (deg in listOf(0.0, 60.0, 120.0)) {
            val r = Math.toRadians(deg)
            val dx = (9 * cos(r)).toFloat(); val dy = (9 * sin(r)).toFloat()
            drawLine(Color.White, Offset(50f - dx, 58f - dy), Offset(50f + dx, 58f + dy), 1.7f, StrokeCap.Round)
        }
        Acc.SCARF -> {
            drawRoundRect(RED, Offset(29f, 37f), Size(42f, 7f), CornerRadius(3f))
            drawRoundRect(RED, Offset(58f, 42f), Size(7f, 17f), CornerRadius(2f))
            drawRect(Color.White, Offset(58f, 49f), Size(7f, 2f))
        }
        Acc.BEARD -> drawArc(Color.White, 0f, 180f, true, Offset(33f, 26f), Size(34f, 26f))
        Acc.BELL -> {
            drawCircle(GOLD, 4.2f, Offset(50f, 45f))
            drawCircle(INK, 1f, Offset(50f, 47f))
        }
        Acc.GIFT -> {
            drawRoundRect(RED, Offset(39f, 58f), Size(22f, 16f), CornerRadius(2f))
            drawRect(GOLD, Offset(48.5f, 58f), Size(3f, 16f))
            drawRect(GOLD, Offset(39f, 64f), Size(22f, 3f))
            drawCircle(GOLD, 3f, Offset(46f, 57f), style = Stroke(1.5f))
            drawCircle(GOLD, 3f, Offset(54f, 57f), style = Stroke(1.5f))
        }
        Acc.STOCKING -> {
            drawRoundRect(RED, Offset(15f, 66f), Size(9f, 11f), CornerRadius(2f))
            drawRoundRect(RED, Offset(15f, 72f), Size(14f, 6f), CornerRadius(3f))
            drawRoundRect(Color.White, Offset(14f, 63f), Size(11f, 4f), CornerRadius(2f))
        }
        Acc.CANDY_CANE -> {
            val white = Color.White
            drawLine(white, Offset(83f, 72f), Offset(83f, 52f), 3f, StrokeCap.Round)
            drawArc(white, 180f, 180f, false, Offset(83f, 46f), Size(9f, 12f), style = Stroke(3f, cap = StrokeCap.Round))
            listOf(55f, 61f, 67f).forEach {
                drawLine(RED, Offset(81.5f, it), Offset(84.5f, it + 2.5f), 1.4f, StrokeCap.Round)
            }
        }
        Acc.EARMUFFS -> {
            drawArc(Color(0xFF455A64), 180f, 180f, false, Offset(30f, 17f), Size(40f, 40f), style = Stroke(1.8f))
            drawCircle(RED, 5.5f, Offset(30f, 34f))
            drawCircle(RED, 5.5f, Offset(70f, 34f))
        }
        Acc.RED_NOSE -> drawCircle(RED, 3.2f, Offset(50f, 33f))
        Acc.CARROT -> drawPath(
            triangle(Offset(47f, 31f), Offset(53f, 31f), Offset(50f, 42f)), Color(0xFFFF9800)
        )
        Acc.SUNGLASSES -> {
            drawRoundRect(Color.Black, Offset(35f, 25f), Size(12f, 7f), CornerRadius(2.5f))
            drawRoundRect(Color.Black, Offset(53f, 25f), Size(12f, 7f), CornerRadius(2.5f))
            drawLine(Color.Black, Offset(47f, 27.5f), Offset(53f, 27.5f), 1.4f)
        }
        Acc.ANTLERS -> {
            val brown = Color(0xFF8D6E63)
            drawLine(brown, Offset(43f, 19f), Offset(38f, 4f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(40.5f, 12f), Offset(33f, 9f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(57f, 19f), Offset(62f, 4f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(59.5f, 12f), Offset(67f, 9f), 2.2f, StrokeCap.Round)
        }
        Acc.ELF_HAT -> {
            val hat = Path().apply { moveTo(32f, 24f); lineTo(68f, 24f); lineTo(75f, 3f); close() }
            drawPath(hat, DARK_GREEN)
            drawRoundRect(RED, Offset(31f, 21f), Size(38f, 5f), CornerRadius(2.5f))
            drawCircle(GOLD, 3.2f, Offset(75f, 3.5f))
        }
        Acc.SANTA_HAT -> {
            val hat = Path().apply {
                moveTo(32f, 24f); cubicTo(34f, 8f, 55f, 2f, 72f, 13f); lineTo(68f, 24f); close()
            }
            drawPath(hat, RED)
            drawRoundRect(Color.White, Offset(30f, 21f), Size(40f, 6f), CornerRadius(3f))
            drawCircle(Color.White, 4.6f, Offset(72f, 13f))
        }
        Acc.TOP_HAT -> {
            drawRoundRect(Color(0xFF212121), Offset(38f, 4f), Size(24f, 16f), CornerRadius(2f))
            drawRoundRect(Color(0xFF212121), Offset(32f, 18f), Size(36f, 4f), CornerRadius(2f))
            drawRect(RED, Offset(38f, 13f), Size(24f, 3.5f))
        }
        Acc.TREE -> {
            drawPath(triangle(Offset(50f, 0f), Offset(41f, 11f), Offset(59f, 11f)), Color(0xFF2E7D32))
            drawPath(triangle(Offset(50f, 6f), Offset(37f, 20f), Offset(63f, 20f)), DARK_GREEN)
            drawCircle(GOLD, 1.7f, Offset(45f, 16f))
            drawCircle(RED, 1.7f, Offset(55f, 16f))
            drawCircle(GOLD, 1.5f, Offset(50f, 11f))
        }
        Acc.STAR -> drawPath(starPath(50f, 8f, 8.5f), GOLD)
        Acc.HALO -> drawOval(GOLD, Offset(38f, 6f), Size(24f, 7f), style = Stroke(2.2f))
        Acc.BOW -> {
            drawPath(triangle(Offset(50f, 17f), Offset(39f, 10f), Offset(39f, 24f)), RED)
            drawPath(triangle(Offset(50f, 17f), Offset(61f, 10f), Offset(61f, 24f)), RED)
            drawCircle(Color(0xFF8E0000), 2.6f, Offset(50f, 17f))
        }
    }
}
