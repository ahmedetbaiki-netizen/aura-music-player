package com.aura.music.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import com.aura.music.data.model.AudioEffectsState
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Manages live Android native audio effects (BassBoost, Virtualizer, PresetReverb, Equalizer)
 * bound to ExoPlayer's active audioSessionId.
 */
class AudioEffectEngine {

    private var boundSessionId: Int = 0
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var presetReverb: PresetReverb? = null
    private var equalizer: Equalizer? = null
    private var latestState: AudioEffectsState = AudioEffectsState()

    fun bindToAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == boundSessionId) return
        release()
        boundSessionId = audioSessionId

        try {
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = true }
        } catch (_: Throwable) {
            bassBoost = null
        }

        try {
            virtualizer = Virtualizer(0, audioSessionId).apply { enabled = true }
        } catch (_: Throwable) {
            virtualizer = null
        }

        try {
            presetReverb = PresetReverb(0, audioSessionId).apply { enabled = true }
        } catch (_: Throwable) {
            presetReverb = null
        }

        try {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
        } catch (_: Throwable) {
            equalizer = null
        }

        applyEffects(latestState)
    }

    fun applyEffects(state: AudioEffectsState) {
        latestState = state

        // BassBoost: strength 0..1000
        try {
            bassBoost?.let { bb ->
                if (bb.strengthSupported) {
                    val strength = (state.bassBoost.coerceIn(0f, 1f) * 1000f).roundToInt().toShort()
                    bb.setStrength(strength)
                }
                bb.enabled = state.bassBoost > 0.01f
            }
        } catch (_: Throwable) {
        }

        // Virtualizer (8D spatial width): strength 0..1000
        try {
            virtualizer?.let { virt ->
                if (virt.strengthSupported) {
                    val strength = (state.virtualizer.coerceIn(0f, 1f) * 1000f).roundToInt().toShort()
                    virt.setStrength(strength)
                }
                virt.enabled = state.virtualizer > 0.01f
            }
        } catch (_: Throwable) {
        }

        // PresetReverb: map 0..1 to PresetReverb presets
        try {
            presetReverb?.let { rev ->
                val level = state.reverb.coerceIn(0f, 1f)
                val preset = when {
                    level < 0.05f -> PresetReverb.PRESET_NONE
                    level < 0.25f -> PresetReverb.PRESET_SMALLROOM
                    level < 0.45f -> PresetReverb.PRESET_MEDIUMROOM
                    level < 0.65f -> PresetReverb.PRESET_LARGEROOM
                    level < 0.85f -> PresetReverb.PRESET_MEDIUMHALL
                    else -> PresetReverb.PRESET_LARGEHALL
                }
                rev.preset = preset
                rev.enabled = level >= 0.05f
            }
        } catch (_: Throwable) {
        }

        // Equalizer: subtle warmth/clarity contour tied to presets
        try {
            equalizer?.let { eq ->
                val bands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range[0].toInt()
                val maxLevel = range[1].toInt()
                for (i in 0 until bands) {
                    val targetMb = when {
                        state.nightcoreEnabled -> if (i >= bands / 2) 250 else -100
                        state.slowedReverbEnabled -> if (i < bands / 2) 250 else -150
                        else -> 0
                    }.coerceIn(minLevel, maxLevel)
                    eq.setBandLevel(i.toShort(), targetMb.toShort())
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try { bassBoost?.release() } catch (_: Throwable) {}
        try { virtualizer?.release() } catch (_: Throwable) {}
        try { presetReverb?.release() } catch (_: Throwable) {}
        try { equalizer?.release() } catch (_: Throwable) {}
        bassBoost = null
        virtualizer = null
        presetReverb = null
        equalizer = null
        boundSessionId = 0
    }

    companion object {
        /**
         * Converts semitone shift (-12..+12) to ExoPlayer PlaybackParameters pitch multiplier.
         */
        fun semitonesToPitchMultiplier(semitones: Float): Float {
            return 2.0.pow((semitones / 12f).toDouble()).toFloat().coerceIn(0.25f, 4.0f)
        }
    }
}
