package com.aura.music.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.aura.music.MainActivity
import com.aura.music.audio.AudioEffectEngine
import com.aura.music.data.model.AudioEffectsState
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

class AuraPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    private val audioEffectEngine = AudioEffectEngine()

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioEffectEngine.bindToAudioSession(audioSessionId)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val sessionId = player.audioSessionId
                    if (sessionId > 0) {
                        audioEffectEngine.bindToAudioSession(sessionId)
                    }
                }
            }
        })

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityIntent)
            .setCallback(AuraSessionCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = mediaSession?.player
        if (currentPlayer == null || !currentPlayer.playWhenReady || currentPlayer.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        audioEffectEngine.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    private inner class AuraSessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                .add(SessionCommand(CMD_APPLY_EFFECTS, Bundle.EMPTY))
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(sessionCommands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            if (customCommand.customAction == CMD_APPLY_EFFECTS) {
                val state = AudioEffectsState(
                    nightcoreEnabled = args.getBoolean(EXTRA_NIGHTCORE, false),
                    slowedReverbEnabled = args.getBoolean(EXTRA_SLOWED_REVERB, false),
                    bassBoost = args.getFloat(EXTRA_BASS_BOOST, 0.40f),
                    virtualizer = args.getFloat(EXTRA_VIRTUALIZER, 0.30f),
                    reverb = args.getFloat(EXTRA_REVERB, 0.25f),
                    pitchSemitones = args.getFloat(EXTRA_PITCH, 0f),
                    speed = args.getFloat(EXTRA_SPEED, 1.0f)
                )
                val pitchMultiplier = AudioEffectEngine.semitonesToPitchMultiplier(state.pitchSemitones)
                player.playbackParameters = PlaybackParameters(
                    state.speed.coerceIn(0.50f, 2.00f),
                    pitchMultiplier
                )
                if (player.audioSessionId > 0) {
                    audioEffectEngine.bindToAudioSession(player.audioSessionId)
                }
                audioEffectEngine.applyEffects(state)
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
            return super.onCustomCommand(session, controller, customCommand, args)
        }
    }

    companion object {
        const val CMD_APPLY_EFFECTS = "com.aura.music.APPLY_EFFECTS"
        const val EXTRA_NIGHTCORE = "nightcore"
        const val EXTRA_SLOWED_REVERB = "slowed_reverb"
        const val EXTRA_BASS_BOOST = "bass_boost"
        const val EXTRA_VIRTUALIZER = "virtualizer"
        const val EXTRA_REVERB = "reverb"
        const val EXTRA_PITCH = "pitch"
        const val EXTRA_SPEED = "speed"

        fun createEffectsBundle(state: AudioEffectsState): Bundle = Bundle().apply {
            putBoolean(EXTRA_NIGHTCORE, state.nightcoreEnabled)
            putBoolean(EXTRA_SLOWED_REVERB, state.slowedReverbEnabled)
            putFloat(EXTRA_BASS_BOOST, state.bassBoost)
            putFloat(EXTRA_VIRTUALIZER, state.virtualizer)
            putFloat(EXTRA_REVERB, state.reverb)
            putFloat(EXTRA_PITCH, state.pitchSemitones)
            putFloat(EXTRA_SPEED, state.speed)
        }
    }
}
