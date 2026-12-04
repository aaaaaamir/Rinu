package ir.music.rinu.amir.feature.playback

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * A Freeverb-style reverb - eight damped comb filters into four all-pass filters per channel - with a
 * high-pass on the send so the lows stay dry. Pure Kotlin, no Android: the same maths whatever plays it,
 * and testable on the JVM. [ReverbProcessor] feeds it interleaved float frames in `[-1, 1]`.
 *
 * The dry signal passes at unity; the wet is blended in at [setParameters]' level, with a little makeup
 * headroom so the sum rarely clips, and the result is clamped to `[-1, 1]`.
 */
internal class ReverbDsp {

    private var sampleRate = 44100
    private var left = ReverbChannel(sampleRate, spread = 0)
    private var right: ReverbChannel? = ReverbChannel(sampleRate, spread = STEREO_SPREAD)

    private var size = 500
    private var level = 400
    private var lowCutHz = 250
    private var wetGain = 0f
    private var trim = 1f

    /** Allocates the delay lines for [sampleRate] and [channelCount] (1 or 2), and clears their state. */
    fun configure(sampleRate: Int, channelCount: Int) {
        this.sampleRate = sampleRate
        left = ReverbChannel(sampleRate, spread = 0)
        right = if (channelCount >= 2) ReverbChannel(sampleRate, spread = STEREO_SPREAD) else null
        applyParameters()
        reset()
    }

    /** [size] and [level] in `0..1000`; [lowCutHz] the frequency below which the reverb is kept out. */
    fun setParameters(size: Int, level: Int, lowCutHz: Int) {
        this.size = size
        this.level = level
        this.lowCutHz = lowCutHz
        applyParameters()
    }

    private fun applyParameters() {
        val size01 = size / 1000f
        val level01 = level / 1000f
        val feedback = 0.70f + 0.23f * size01
        wetGain = level01 * WET_SCALE
        trim = 1f / (1f + 0.5f * level01)
        left.setParameters(feedback, lowCutHz, sampleRate)
        right?.setParameters(feedback, lowCutHz, sampleRate)
    }

    /** Clears the delay lines and filter state - on a seek, so an old tail does not bleed into the new position. */
    fun reset() {
        left.reset()
        right?.reset()
    }

    /** Processes [frames] interleaved frames of [samples] in place. */
    fun process(samples: FloatArray, frames: Int) {
        val r = right
        if (r == null) {
            for (f in 0 until frames) {
                val x = samples[f]
                samples[f] = ((x + wetGain * left.process(x)) * trim).coerceIn(-1f, 1f)
            }
        } else {
            var i = 0
            for (f in 0 until frames) {
                val xl = samples[i]
                val xr = samples[i + 1]
                val wl = left.process(xl)
                val wr = r.process(xr)
                samples[i] = ((xl + wetGain * wl) * trim).coerceIn(-1f, 1f)
                samples[i + 1] = ((xr + wetGain * wr) * trim).coerceIn(-1f, 1f)
                i += 2
            }
        }
    }

    private companion object {
        /** How much the wet is scaled by the level - kept modest so the dry + wet sum keeps headroom. */
        const val WET_SCALE = 2.0f
    }
}

/** One channel's reverb: the high-passed send into the comb bank, then the all-pass chain. */
private class ReverbChannel(sampleRate: Int, spread: Int) {

    private val scale = sampleRate / 44100f
    private val combs = Array(COMB_TUNINGS.size) { CombFilter(max(1, (COMB_TUNINGS[it] * scale).toInt())) }
    private val allpasses = Array(ALLPASS_TUNINGS.size) { AllpassFilter(max(1, ((ALLPASS_TUNINGS[it] + spread) * scale).toInt())) }
    private val highpass = BiquadHighpass()

    fun setParameters(feedback: Float, lowCutHz: Int, sampleRate: Int) {
        for (comb in combs) comb.feedback = feedback
        highpass.setCutoff(lowCutHz.toFloat(), sampleRate.toFloat())
    }

    fun reset() {
        for (comb in combs) comb.reset()
        for (allpass in allpasses) allpass.reset()
        highpass.reset()
    }

    fun process(input: Float): Float {
        val send = highpass.process(input * FIXED_GAIN)
        var out = 0f
        for (comb in combs) out += comb.process(send)
        for (allpass in allpasses) out = allpass.process(out)
        return out
    }

    private companion object {
        const val FIXED_GAIN = 0.015f
    }
}

/** A comb filter with a one-pole low-pass in its feedback loop - Freeverb's damping, keeping the tail dark. */
private class CombFilter(size: Int) {

    private val buffer = FloatArray(size)
    private var index = 0
    private var filterStore = 0f
    var feedback = 0.815f

    fun process(input: Float): Float {
        val output = buffer[index]
        filterStore = output * (1f - DAMP) + filterStore * DAMP
        buffer[index] = input + filterStore * feedback
        index = if (index + 1 == buffer.size) 0 else index + 1
        return output
    }

    fun reset() {
        buffer.fill(0f)
        index = 0
        filterStore = 0f
    }

    private companion object {
        const val DAMP = 0.14f
    }
}

/** An all-pass filter - Freeverb's diffusion, feedback fixed at a half. */
private class AllpassFilter(size: Int) {

    private val buffer = FloatArray(size)
    private var index = 0

    fun process(input: Float): Float {
        val buffered = buffer[index]
        val output = -input + buffered
        buffer[index] = input + buffered * 0.5f
        index = if (index + 1 == buffer.size) 0 else index + 1
        return output
    }

    fun reset() {
        buffer.fill(0f)
        index = 0
    }
}

/** A second-order high-pass (RBJ cookbook, Q = 0.707), direct form I - the reverb's low cut. */
internal class BiquadHighpass {

    private var b0 = 1f
    private var b1 = 0f
    private var b2 = 0f
    private var a1 = 0f
    private var a2 = 0f
    private var x1 = 0f
    private var x2 = 0f
    private var y1 = 0f
    private var y2 = 0f

    fun setCutoff(cutoffHz: Float, sampleRate: Float) {
        val w0 = 2.0 * PI * cutoffHz / sampleRate
        val cw = cos(w0)
        val sw = sin(w0)
        val alpha = sw / (2.0 * 0.7071)
        val a0 = 1.0 + alpha
        b0 = ((1.0 + cw) / 2.0 / a0).toFloat()
        b1 = (-(1.0 + cw) / a0).toFloat()
        b2 = b0
        a1 = (-2.0 * cw / a0).toFloat()
        a2 = ((1.0 - alpha) / a0).toFloat()
    }

    fun process(x: Float): Float {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y
    }

    fun reset() {
        x1 = 0f
        x2 = 0f
        y1 = 0f
        y2 = 0f
    }
}

/** Freeverb's comb tunings, in samples at 44.1 kHz - scaled to the playing rate. */
private val COMB_TUNINGS = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)

/** Freeverb's all-pass tunings, in samples at 44.1 kHz. */
private val ALLPASS_TUNINGS = intArrayOf(556, 441, 341, 225)

/** The right channel's delays sit this many samples past the left's, so the two ears do not ring as one. */
private const val STEREO_SPREAD = 23
