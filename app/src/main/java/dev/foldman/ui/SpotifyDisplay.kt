package dev.foldman.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.foldman.deck.DeckUi
import dev.foldman.deck.Transport

private val SpGreen = Color(0xFF1ED760)
private val SpBg = Color(0xFF121212)
private val SpText = Color(0xFFFFFFFF)
private val SpDim = Color(0xFFB3B3B3)

/**
 * Replaces the cassette in the window while Spotify is the source: the app's own now-playing
 * information (cover, title, artist, album and progress) on a dark panel. Drawn in window pixels.
 */
fun DrawScope.drawSpotifyDisplay(ui: DeckUi, nowMs: Long, measurer: TextMeasurer, rim: Float) {
    val w = size.width
    val h = size.height
    val pad = rim * 2.4f
    val corner = CornerRadius(rim * 1.2f)
    val playing = ui.transport == Transport.PLAYING

    drawRoundRect(Color(0xFF050807), Offset(pad - rim * 0.6f, pad - rim * 0.6f), Size(w - pad * 2 + rim * 1.2f, h - pad * 2 + rim * 1.2f), corner)
    drawRoundRect(SpBg, Offset(pad, pad), Size(w - pad * 2, h - pad * 2), corner)

    // Cover, square, on the left.
    val cover = h - pad * 2 - rim * 3f
    val cx = pad + rim * 1.5f
    val cy = pad + rim * 1.5f
    val coverRect = Rect(cx, cy, cx + cover, cy + cover)
    val art = ui.artwork
    clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(coverRect, CornerRadius(rim * 0.8f))) }) {
        if (art != null) drawCroppedImage(art, coverRect)
        else {
            drawRect(Brush.linearGradient(listOf(Color(0xFF2A2A2A), Color(0xFF181818)), coverRect.topLeft, coverRect.bottomRight), coverRect.topLeft, coverRect.size)
            val note = measurer.measure("♪", TextStyle(color = SpGreen.copy(alpha = 0.8f), fontSize = (cover * 0.5f).toSp()))
            drawText(note, topLeft = Offset(coverRect.center.x - note.size.width / 2f, coverRect.center.y - note.size.height / 2f))
        }
    }

    val left = coverRect.right + rim * 3f
    val right = w - pad - rim * 2f
    val textW = right - left

    // Header: green dot and name of the service, with a playing indicator on the right.
    val headSize = cover * 0.115f
    val head = measurer.measure("SPOTIFY", TextStyle(color = SpGreen, fontWeight = FontWeight.Black, fontSize = headSize.toSp(), letterSpacing = (headSize * 0.18f).toSp()), maxLines = 1, softWrap = false)
    drawCircle(SpGreen, headSize * 0.42f, Offset(left + headSize * 0.42f, cy + head.size.height / 2f))
    drawText(head, topLeft = Offset(left + headSize * 1.2f, cy))
    if (playing) {
        // Three little bars moving, like the app's own playing glyph.
        val bx = right - headSize * 1.6f
        val base = cy + head.size.height
        for (i in 0 until 3) {
            val phase = (nowMs / 1000f) * (5f + i * 1.7f) + i * 1.3f
            val bh = head.size.height * (0.35f + 0.65f * (0.5f + 0.5f * kotlin.math.sin(phase)))
            drawRect(SpGreen, Offset(bx + i * headSize * 0.55f, base - bh), Size(headSize * 0.35f, bh))
        }
    }

    val title = ui.title.ifBlank { "Spotify" }
    val titleStyle = TextStyle(color = SpText, fontWeight = FontWeight.Bold, fontSize = (cover * 0.20f).toSp())
    val artistStyle = TextStyle(color = SpDim, fontSize = (cover * 0.145f).toSp())
    val albumStyle = TextStyle(color = SpDim.copy(alpha = 0.7f), fontSize = (cover * 0.12f).toSp())
    var y = cy + head.size.height + cover * 0.07f
    clipRect(left, cy, right, cy + cover) {
        val t = measurer.measure(title, titleStyle, maxLines = 1, softWrap = false)
        marquee(t, left, y, textW, nowMs, 0)
        y += t.size.height + cover * 0.02f
        if (ui.artist.isNotBlank()) {
            val a = measurer.measure(ui.artist, artistStyle, maxLines = 1, softWrap = false)
            marquee(a, left, y, textW, nowMs, 1)
            y += a.size.height + cover * 0.01f
        }
        if (ui.album.isNotBlank()) {
            val al = measurer.measure(ui.album, albumStyle, maxLines = 1, softWrap = false)
            marquee(al, left, y, textW, nowMs, 2)
        }
    }

    // Progress bar with elapsed and total time along the bottom edge of the cover.
    val timeStyle = TextStyle(color = SpDim, fontFamily = FontFamily.Monospace, fontSize = (cover * 0.095f).toSp())
    val elapsed = measurer.measure(formatTime(ui.positionMs), timeStyle, maxLines = 1, softWrap = false)
    val total = measurer.measure(if (ui.durationMs > 0) formatTime(ui.durationMs) else "--:--", timeStyle, maxLines = 1, softWrap = false)
    val barY = cy + cover - elapsed.size.height - rim * 1.6f
    val barH = rim * 0.9f
    drawRoundRect(Color(0xFF4D4D4D), Offset(left, barY), Size(textW, barH), CornerRadius(barH / 2f))
    val frac = ui.progress
    if (frac > 0f) drawRoundRect(SpGreen, Offset(left, barY), Size(textW * frac, barH), CornerRadius(barH / 2f))
    drawCircle(SpText, barH * 1.1f, Offset(left + textW * frac, barY + barH / 2f))
    drawText(elapsed, topLeft = Offset(left, cy + cover - elapsed.size.height))
    drawText(total, topLeft = Offset(right - total.size.width, cy + cover - total.size.height))
}
