package ir.music.rinu.amir.feature.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import ir.music.rinu.amir.core.common.di.ApplicationScope
import ir.music.rinu.amir.core.datastore.EqualizerSettings
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The equalizer's reverb, in the player's audio pipeline: a [ReverbDsp] over the PCM the decoder produces,
 * playing the stored [EqualizerSettings] as they change - on or off, its size, level and low cut - whether or
 * not a screen is open. Part of the equalizer, so it sounds only while sound shaping is on and reverb with it.
 *
 * Handles 16-bit and float PCM, mono or stereo; with reverb off the samples pass through untouched. Attached by
 * [PlaybackService] through [rinuRenderersFactory], the one player that carries the equalizer.
 */
@OptIn(UnstableApi::class)
@Singleton
class ReverbProcessor @Inject constructor(
    settings: EqualizerSettings,
    @ApplicationScope scope: CoroutineScope,
) : AudioProcessor {

    private data class Config(val enabled: Boolean, val size: Int, val level: Int, val lowCutHz: Int)

    @Volatile
    private var config = Config(enabled = false, size = 500, level = 400, lowCutHz = 250)
    private var applied: Config? = null

    private val dsp = ReverbDsp()
    private var format: AudioProcessor.AudioFormat = AudioProcessor.AudioFormat.NOT_SET
    private var scratch = FloatArray(0)
    private var buffer: ByteBuffer = EMPTY_BUFFER
    private var bufferReady = false
    private var inputEnded = false

    init {
        scope.launch {
            settings.choices.flow.collect { choices ->
                val sound = choices.sound
                config = Config(
                    enabled = choices.enabled && sound.reverbEnabled,
                    size = sound.reverbSize,
                    level = sound.reverbLevel,
                    lowCutHz = sound.reverbLowCutHz,
                )
            }
        }
    }

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT && inputAudioFormat.encoding != C.ENCODING_PCM_FLOAT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        if (inputAudioFormat.channelCount !in 1..2) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        format = inputAudioFormat
        dsp.configure(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
        applied = null
        bufferReady = false
        inputEnded = false
        return inputAudioFormat
    }

    override fun isActive(): Boolean = format != AudioProcessor.AudioFormat.NOT_SET

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return
        if (buffer.capacity() < remaining) {
            buffer = ByteBuffer.allocateDirect(remaining).order(ByteOrder.nativeOrder())
        } else {
            buffer.clear()
        }
        val out = buffer
        val cfg = config
        if (!cfg.enabled) {
            // Off: the samples pass through bit for bit.
            out.put(inputBuffer)
        } else {
            if (applied != cfg) {
                dsp.setParameters(cfg.size, cfg.level, cfg.lowCutHz)
                applied = cfg
            }
            val channels = format.channelCount
            val float = format.encoding == C.ENCODING_PCM_FLOAT
            val sampleCount = remaining / if (float) 4 else 2
            val frames = sampleCount / channels
            val samples = if (scratch.size < sampleCount) FloatArray(sampleCount).also { scratch = it } else scratch
            if (float) {
                for (i in 0 until sampleCount) samples[i] = inputBuffer.getFloat()
            } else {
                for (i in 0 until sampleCount) samples[i] = inputBuffer.getShort() / 32768f
            }
            dsp.process(samples, frames)
            if (float) {
                for (i in 0 until sampleCount) out.putFloat(samples[i])
            } else {
                for (i in 0 until sampleCount) {
                    out.putShort((samples[i] * 32768f).roundToInt().coerceIn(-32768, 32767).toShort())
                }
            }
            inputBuffer.position(inputBuffer.limit())
        }
        out.flip()
        bufferReady = true
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        if (!bufferReady) return EMPTY_BUFFER
        bufferReady = false
        return buffer
    }

    override fun isEnded(): Boolean = inputEnded && !bufferReady

    override fun flush() {
        dsp.reset()
        bufferReady = false
        inputEnded = false
    }

    override fun reset() {
        format = AudioProcessor.AudioFormat.NOT_SET
        scratch = FloatArray(0)
        bufferReady = false
        inputEnded = false
        applied = null
    }

    private companion object {
        val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
    }
}
