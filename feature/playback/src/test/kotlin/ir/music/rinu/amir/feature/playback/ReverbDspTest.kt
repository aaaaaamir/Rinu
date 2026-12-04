package ir.music.rinu.amir.feature.playback

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertTrue
import org.junit.Test

/** The reverb's maths, on the JVM: it stays bounded, decays, keeps the lows out, and passes dry at level zero. */
class ReverbDspTest {

    private fun dsp(channels: Int = 1, size: Int = 500, level: Int = 400, lowCut: Int = 250): ReverbDsp =
        ReverbDsp().apply {
            configure(48000, channels)
            setParameters(size, level, lowCut)
        }

    @Test
    fun impulseIsBoundedAndDecays() {
        val d = dsp()
        val n = 48000 * 2
        val x = FloatArray(n)
        x[0] = 1f
        d.process(x, n)
        assertTrue(x.all { it.isFinite() && it in -1f..1f })
        assertTrue(energy(x, 0, 4800) > energy(x, n - 4800, n) * 100)
    }

    @Test
    fun levelZeroPassesDryUntouched() {
        val d = dsp(level = 0)
        val n = 2000
        val x = FloatArray(n) { (0.3 * sin(2 * PI * 440 * it / 48000)).toFloat() }
        val dry = x.copyOf()
        d.process(x, n)
        for (i in 0 until n) assertTrue(abs(x[i] - dry[i]) < 1e-4f)
    }

    @Test
    fun stereoStaysBounded() {
        val d = dsp(channels = 2, level = 800, size = 800)
        val frames = 48000
        val x = FloatArray(frames * 2) { (0.6 * sin(2 * PI * 220 * (it / 2) / 48000)).toFloat() }
        d.process(x, frames)
        assertTrue(x.all { it.isFinite() && it in -1f..1f })
    }

    @Test
    fun highpassKeepsLowsOut() {
        fun rms(freq: Double): Double {
            val hp = BiquadHighpass()
            hp.setCutoff(250f, 48000f)
            var sum = 0.0
            for (i in 0 until 48000) {
                val y = hp.process(sin(2 * PI * freq * i / 48000).toFloat())
                if (i >= 12000) sum += y.toDouble() * y
            }
            return sqrt(sum / 36000)
        }
        // A 2nd-order high-pass at 250 Hz: 100 Hz is well below it, 1 kHz well above.
        assertTrue(rms(100.0) < rms(1000.0) * 0.3)
    }

    private fun energy(x: FloatArray, from: Int, to: Int): Double {
        var s = 0.0
        for (i in from until to) s += x[i].toDouble() * x[i]
        return s
    }
}
