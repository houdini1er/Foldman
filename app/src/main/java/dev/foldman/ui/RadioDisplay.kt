package dev.foldman.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.foldman.deck.DeckUi
import dev.foldman.deck.Source
import dev.foldman.deck.Transport
import dev.foldman.playback.AudioLevels
import kotlin.math.exp

/** Smoothed band heights and falling peak caps for the radio's equaliser. */
@Stable
class RadioEq {
    val level = FloatArray(AudioLevels.BANDS)
    val peak = FloatArray(AudioLevels.BANDS)
    private val hold = FloatArray(AudioLevels.BANDS)

    fun step(dt: Float, playing: Boolean) {
        val target = if (playing) AudioLevels.readBands() else FloatArray(AudioLevels.BANDS)
        for (i in level.indices) {
            // Quick attack, slower release, like an analyser.
            val k = if (target[i] > level[i]) 1f - exp(-dt * 40f) else 1f - exp(-dt * 7f)
            level[i] += (target[i] - level[i]) * k
            if (level[i] >= peak[i]) { peak[i] = level[i]; hold[i] = 0.45f }
            else if (hold[i] > 0f) hold[i] -= dt
            else peak[i] = (peak[i] - dt * 0.55f).coerceAtLeast(level[i])
        }
    }
}

/** A frame clock plus the equaliser state for the radio display; idle when [active] is false. */
@Composable
fun rememberRadioClock(active: Boolean, playing: Boolean): Pair<RadioEq, () -> Long> {
    val eq = remember { RadioEq() }
    var now by remember { mutableLongStateOf(0L) }
    val isPlaying by rememberUpdatedState(playing)
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        var last = 0L
        while (true) {
            androidx.compose.runtime.withFrameNanos { t ->
                val dt = if (last == 0L) 0f else ((t - last) / 1e9f).coerceAtMost(0.05f)
                last = t
                eq.step(dt, isPlaying)
                now = t / 1_000_000L
            }
        }
    }
    return eq to { now }
}

private val LcdBg = Color(0xFF0B1A12)
private val LcdOn = Color(0xFF7CFFB0)
private val LcdDim = Color(0xFF3F8F66)

/** The station name and the song that is on. The backend puts the station in "artist" when it has a song title. */
fun radioLines(ui: DeckUi): Pair<String, String> {
    val onSong = ui.artist.isNotBlank() && ui.artist != "Live"
    val station = (if (onSong) ui.artist else ui.title).ifBlank { "WEB RADIO" }
    val song = if (onSong) ui.title else ""
    return station to song
}

/**
 * Replaces the cassette in the window while the radio is the source: a green LCD with the station
 * name and the song scrolling past, and a 16-band spectrum analyser underneath. Drawn in window pixels.
 */
fun DrawScope.drawRadioDisplay(ui: DeckUi, eq: RadioEq, nowMs: Long, measurer: TextMeasurer, rim: Float) {
    val w = size.width
    val h = size.height
    val pad = rim * 2.4f
    val lcdH = h * 0.40f
    val lcdTop = pad
    val lcdW = w - pad * 2
    val corner = CornerRadius(rim * 1.2f)
    val playing = ui.transport == Transport.PLAYING

    // LCD bezel and glass.
    drawRoundRect(Color(0xFF050807), Offset(pad - rim * 0.6f, lcdTop - rim * 0.6f), Size(lcdW + rim * 1.2f, lcdH + rim * 1.2f), corner)
    drawRoundRect(LcdBg, Offset(pad, lcdTop), Size(lcdW, lcdH), corner)

    val (station, song) = radioLines(ui)
    val textInset = rim * 2f
    val clipW = lcdW - textInset * 2
    clipRect(pad + textInset, lcdTop, pad + textInset + clipW, lcdTop + lcdH) {
        // Station name, fixed (it scrolls only if it cannot fit).
        val nameStyle = TextStyle(color = LcdOn, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = (lcdH * 0.30f).toSp(), letterSpacing = (lcdH * 0.02f).toSp())
        val name = measurer.measure(station.uppercase(), nameStyle, maxLines = 1, softWrap = false)
        marquee(name, pad + textInset, lcdTop + lcdH * 0.07f, clipW, nowMs, 0)
        // Song title, scrolling.
        val songStyle = TextStyle(color = LcdOn.copy(alpha = 0.92f), fontFamily = FontFamily.Monospace, fontSize = (lcdH * 0.27f).toSp())
        val shown = song.ifBlank { if (playing) "LIVE" else "PAUSED" }
        val line = measurer.measure(shown.uppercase(), songStyle, maxLines = 1, softWrap = false)
        marquee(line, pad + textInset, lcdTop + lcdH * 0.55f, clipW, nowMs, 1)
    }
    // Faint scan lines and glare on the glass.
    var y = lcdTop
    while (y < lcdTop + lcdH) { drawLine(Color.Black.copy(alpha = 0.18f), Offset(pad, y), Offset(pad + lcdW, y), 1f); y += rim * 1.1f }
    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), lcdTop, lcdTop + lcdH * 0.5f), Offset(pad, lcdTop), Size(lcdW, lcdH), corner)
    // ON AIR lamp.
    val lampOn = playing && (nowMs / 600) % 2 == 0L
    drawCircle(if (playing) (if (lampOn) Color(0xFFFF4B3E) else Color(0xFF7A1F1A)) else Color(0xFF3A2A28), rim * 0.9f, Offset(pad + lcdW - rim * 2f, lcdTop + rim * 2f))

    // Spectrum analyser.
    val top = lcdTop + lcdH + rim * 2.4f
    val bottom = h - pad
    val n = AudioLevels.BANDS
    val gap = rim * 0.9f
    val barW = (lcdW - gap * (n - 1)) / n
    val segs = 12
    val segGap = rim * 0.45f
    val segH = ((bottom - top) - segGap * (segs - 1)) / segs
    drawRoundRect(Color(0xFF070908), Offset(pad - rim * 0.6f, top - rim * 0.8f), Size(lcdW + rim * 1.2f, bottom - top + rim * 1.6f), corner)
    for (b in 0 until n) {
        val x = pad + b * (barW + gap)
        val lit = (eq.level[b] * segs + 0.15f).toInt().coerceIn(0, segs)
        val cap = (eq.peak[b] * segs).toInt().coerceIn(0, segs - 1)
        for (s in 0 until segs) {
            val yy = bottom - (s + 1) * segH - s * segGap
            val on = s < lit || (s == cap && eq.peak[b] > 0.04f)
            val base = when {
                s >= segs - 2 -> Color(0xFFFF4B3E)
                s >= segs - 5 -> Color(0xFFFFB13B)
                else -> Color(0xFF4CE08A)
            }
            drawRoundRect(if (on) base else base.copy(alpha = 0.10f), Offset(x, yy), Size(barW, segH), CornerRadius(rim * 0.25f))
        }
    }
}

/** Draws [text] at ([x], [y]); wider than [width] it scrolls left, with a pause at the start. */
internal fun DrawScope.marquee(text: androidx.compose.ui.text.TextLayoutResult, x: Float, y: Float, width: Float, nowMs: Long, lane: Int) {
    val tw = text.size.width.toFloat()
    if (tw <= width) {
        drawText(text, topLeft = Offset(x, y))
        return
    }
    val gap = width * 0.35f
    val period = tw + gap
    val speed = width * 0.28f // pixels per second
    val pause = 1600L
    val cycleMs = (period / speed * 1000f).toLong() + pause
    val t = (nowMs + lane * 700L) % cycleMs
    val shift = if (t < pause) 0f else (t - pause) / 1000f * speed
    translate(-shift, 0f) {
        drawText(text, topLeft = Offset(x, y))
        drawText(text, topLeft = Offset(x + period, y))
    }
}
