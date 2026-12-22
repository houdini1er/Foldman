package dev.foldman.playback

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Taps the local player's PCM so the VU needles follow the actual music. Levels are RMS in 0..1
 * per channel; [read] returns silence once buffers stop arriving (paused, stopped).
 */
@OptIn(UnstableApi::class)
object AudioLevels : TeeAudioProcessor.AudioBufferSink {
    @Volatile private var left = 0f
    @Volatile private var right = 0f
    @Volatile private var updatedAt = 0L
    private var channels = 2
    private var encoding = C.ENCODING_PCM_16BIT
    private var sampleRate = 44100

    // Spectrum for the radio's equaliser: mono samples gathered into FFT_SIZE frames, folded into BANDS.
    const val BANDS = 16
    private const val FFT_SIZE = 1024
    private val window = FloatArray(FFT_SIZE) { (0.5 - 0.5 * cos(2 * PI * it / (FFT_SIZE - 1))).toFloat() }
    private val re = FloatArray(FFT_SIZE)
    private val im = FloatArray(FFT_SIZE)
    private val ring = FloatArray(FFT_SIZE)
    private var filled = 0
    @Volatile private var bands = FloatArray(BANDS)

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        channels = channelCount
        this.encoding = encoding
        sampleRate = sampleRateHz.coerceAtLeast(8000)
        filled = 0
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (encoding != C.ENCODING_PCM_16BIT || channels < 1) return
        val samples = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        var sumL = 0.0
        var sumR = 0.0
        var frames = 0
        while (samples.remaining() >= channels) {
            val l = samples.get() / 32768.0
            val r = if (channels > 1) samples.get() / 32768.0 else l
            repeat(channels - 2) { samples.get() }
            ring[filled++] = ((l + r) * 0.5).toFloat()
            if (filled == FFT_SIZE) { analyse(); filled = 0 }
            sumL += l * l
            sumR += r * r
            frames++
        }
        if (frames == 0) return
        left = sqrt(sumL / frames).toFloat()
        right = sqrt(sumR / frames).toFloat()
        updatedAt = SystemClock.elapsedRealtime()
    }

    fun read(): Pair<Float, Float> =
        if (SystemClock.elapsedRealtime() - updatedAt > 250) 0f to 0f else left to right

    /** Windowed FFT of the last frame, folded into log-spaced bands (60 Hz to 14 kHz), each 0..1. */
    private fun analyse() {
        for (i in 0 until FFT_SIZE) { re[i] = ring[i] * window[i]; im[i] = 0f }
        fft()
        val out = FloatArray(BANDS)
        val binHz = sampleRate.toFloat() / FFT_SIZE
        val top = minOf(14000f, sampleRate / 2f - 1f)
        for (b in 0 until BANDS) {
            val lo = 60f * Math.pow((top / 60f).toDouble(), b.toDouble() / BANDS).toFloat()
            val hi = 60f * Math.pow((top / 60f).toDouble(), (b + 1.0) / BANDS).toFloat()
            val from = (lo / binHz).toInt().coerceIn(1, FFT_SIZE / 2 - 1)
            val to = (hi / binHz).toInt().coerceIn(from, FFT_SIZE / 2 - 1)
            var peak = 0f
            for (k in from..to) peak = maxOf(peak, sqrt(re[k] * re[k] + im[k] * im[k]))
            val db = 20f * log10(peak / (FFT_SIZE / 4f) + 1e-6f)
            // -60 dB is the floor; pink-ish music tilts down with frequency, so lift the highs a little.
            out[b] = ((db + 62f + b * 0.9f) / 52f).coerceIn(0f, 1f)
        }
        bands = out
    }

    private fun fft() {
        val n = FFT_SIZE
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) { val tr = re[i]; re[i] = re[j]; re[j] = tr; val ti = im[i]; im[i] = im[j]; im[j] = ti }
        }
        var len = 2
        while (len <= n) {
            val ang = -2.0 * PI / len
            val wr = cos(ang).toFloat()
            val wi = sin(ang).toFloat()
            var i = 0
            while (i < n) {
                var cr = 1f
                var ci = 0f
                for (k in 0 until len / 2) {
                    val a = i + k
                    val b = a + len / 2
                    val xr = re[b] * cr - im[b] * ci
                    val xi = re[b] * ci + im[b] * cr
                    re[b] = re[a] - xr; im[b] = im[a] - xi
                    re[a] += xr; im[a] += xi
                    val nr = cr * wr - ci * wi
                    ci = cr * wi + ci * wr
                    cr = nr
                }
                i += len
            }
            len = len shl 1
        }
    }

    /** The equaliser bands, all zero once buffers stop arriving. */
    fun readBands(): FloatArray =
        if (SystemClock.elapsedRealtime() - updatedAt > 250) FloatArray(BANDS) else bands
}
