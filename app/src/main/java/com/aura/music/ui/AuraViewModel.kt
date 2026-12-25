package com.aura.music.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.aura.music.data.media.LocalMusicScanner
import com.aura.music.data.model.AppFontOption
import com.aura.music.data.model.AppearanceState
import com.aura.music.data.model.AudioEffectsState
import com.aura.music.data.model.GlassStyle
import com.aura.music.data.model.RepeatMode
import com.aura.music.data.model.ThemeMode
import com.aura.music.data.model.Track
import com.aura.music.data.model.WallpaperPreset
import com.aura.music.data.settings.SettingsRepository
import com.aura.music.playback.AuraPlaybackService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuraTab {
    PLAYER,
    EFFECTS,
    APPEARANCE
}

data class PlaybackUiState(
    val tracks: List<Track> = emptyList(),
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val isScanning: Boolean = false,
    val searchQuery: String = ""
)

class AuraViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)

    val appearanceState: StateFlow<AppearanceState> = settingsRepo.appearanceFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppearanceState())

    val audioEffectsState: StateFlow<AudioEffectsState> = settingsRepo.audioEffectsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AudioEffectsState())

    private val _playbackState = MutableStateFlow(PlaybackUiState())
    val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

    private val _activeTab = MutableStateFlow(AuraTab.PLAYER)
    val activeTab: StateFlow<AuraTab> = _activeTab.asStateFlow()

    private val _showLibrarySheet = MutableStateFlow(false)
    val showLibrarySheet: StateFlow<Boolean> = _showLibrarySheet.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    init {
        connectToPlaybackService()
        startPositionTicker()
    }

    private fun connectToPlaybackService() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, AuraPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                attachControllerListener(controller)
                syncFromController(controller)
                pushEffectsToService(audioEffectsState.value)
            } catch (_: Exception) {
            }
        }, MoreExecutors.directExecutor())
    }

    private fun attachControllerListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncCurrentTrackFromController(controller)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                syncCurrentTrackFromController(controller)
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _playbackState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                val mapped = when (repeatMode) {
                    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                    else -> RepeatMode.OFF
                }
                _playbackState.update { it.copy(repeatMode = mapped) }
            }
        })
    }

    private fun syncFromController(controller: MediaController) {
        syncCurrentTrackFromController(controller)
        _playbackState.update {
            it.copy(
                isPlaying = controller.isPlaying,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = when (controller.repeatMode) {
                    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                    else -> RepeatMode.OFF
                }
            )
        }
    }

    private fun syncCurrentTrackFromController(controller: MediaController) {
        val currentId = controller.currentMediaItem?.mediaId?.toLongOrNull()
        val matched = _playbackState.value.tracks.firstOrNull { it.id == currentId }
        val duration = controller.duration.takeIf { it > 0 } ?: matched?.durationMs ?: 0L
        _playbackState.update {
            it.copy(
                currentTrack = matched ?: it.currentTrack,
                durationMs = duration,
                positionMs = controller.currentPosition.coerceAtLeast(0L)
            )
        }
    }

    private fun startPositionTicker() {
        viewModelScope.launch {
            while (true) {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        val pos = controller.currentPosition.coerceAtLeast(0L)
                        val dur = controller.duration.takeIf { it > 0 }
                            ?: _playbackState.value.currentTrack?.durationMs
                            ?: 0L
                        _playbackState.update {
                            it.copy(positionMs = pos, durationMs = dur)
                        }
                    }
                }
                delay(200L)
            }
        }
    }

    fun scanLocalSongs() {
        viewModelScope.launch {
            _playbackState.update { it.copy(isScanning = true) }
            val tracks = LocalMusicScanner.scanLocalAudio(getApplication())
            _playbackState.update { state ->
                val current = state.currentTrack ?: tracks.firstOrNull()
                state.copy(
                    tracks = tracks,
                    currentTrack = current,
                    durationMs = current?.durationMs ?: 0L,
                    isScanning = false
                )
            }
            val controller = mediaController
            if (controller != null && controller.mediaItemCount == 0 && tracks.isNotEmpty()) {
                val items = tracks.map { it.toMediaItem() }
                controller.setMediaItems(items, 0, 0L)
                controller.prepare()
            }
        }
    }

    fun playTrack(track: Track) {
        val controller = mediaController ?: return
        val tracks = _playbackState.value.tracks
        val index = tracks.indexOfFirst { it.id == track.id }.takeIf { it >= 0 } ?: 0

        if (controller.mediaItemCount != tracks.size) {
            controller.setMediaItems(tracks.map { it.toMediaItem() }, index, 0L)
        } else {
            controller.seekTo(index, 0L)
        }
        controller.prepare()
        controller.play()
        pushEffectsToService(audioEffectsState.value)

        _playbackState.update {
            it.copy(
                currentTrack = track,
                durationMs = track.durationMs,
                positionMs = 0L,
                isPlaying = true
            )
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) {
            val first = _playbackState.value.tracks.firstOrNull() ?: return
            playTrack(first)
            return
        }
        if (controller.isPlaying) {
            controller.pause()
        } else {
            controller.play()
            pushEffectsToService(audioEffectsState.value)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        controller.seekTo(positionMs)
        _playbackState.update { it.copy(positionMs = positionMs) }
    }

    fun nextTrack() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
        } else if (controller.mediaItemCount > 0) {
            controller.seekTo(0, 0L)
            controller.play()
        }
    }

    fun previousTrack() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            controller.play()
        } else if (controller.mediaItemCount > 0) {
            controller.seekTo(controller.mediaItemCount - 1, 0L)
            controller.play()
        }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        val next = !controller.shuffleModeEnabled
        controller.shuffleModeEnabled = next
        _playbackState.update { it.copy(shuffleEnabled = next) }
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val nextExo = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        controller.repeatMode = nextExo
    }

    fun selectTab(tab: AuraTab) {
        _activeTab.value = tab
    }

    fun setShowLibrarySheet(show: Boolean) {
        _showLibrarySheet.value = show
    }

    fun updateSearchQuery(query: String) {
        _playbackState.update { it.copy(searchQuery = query) }
    }

    // --- Audio Effects ---

    fun toggleNightcore(enabled: Boolean) {
        val current = audioEffectsState.value
        val updated = if (enabled) {
            current.copy(
                nightcoreEnabled = true,
                slowedReverbEnabled = false,
                speed = 1.25f,
                pitchSemitones = 3f,
                reverb = 0.15f
            )
        } else {
            current.copy(
                nightcoreEnabled = false,
                speed = 1.00f,
                pitchSemitones = 0f
            )
        }
        updateEffects(updated)
    }

    fun toggleSlowedReverb(enabled: Boolean) {
        val current = audioEffectsState.value
        val updated = if (enabled) {
            current.copy(
                slowedReverbEnabled = true,
                nightcoreEnabled = false,
                speed = 0.80f,
                pitchSemitones = -2f,
                reverb = 0.85f
            )
        } else {
            current.copy(
                slowedReverbEnabled = false,
                speed = 1.00f,
                pitchSemitones = 0f,
                reverb = 0.25f
            )
        }
        updateEffects(updated)
    }

    fun updateEffects(updated: AudioEffectsState) {
        viewModelScope.launch {
            settingsRepo.saveAudioEffects(updated)
        }
        pushEffectsToService(updated)
    }

    fun resetEffects() {
        val defaults = AudioEffectsState()
        updateEffects(defaults)
    }

    private fun pushEffectsToService(state: AudioEffectsState) {
        val controller = mediaController ?: return
        val command = SessionCommand(AuraPlaybackService.CMD_APPLY_EFFECTS, Bundle.EMPTY)
        controller.sendCustomCommand(command, AuraPlaybackService.createEffectsBundle(state))
    }

    // --- Appearance ---

    fun setThemeMode(mode: ThemeMode) = updateAppearance { it.copy(themeMode = mode) }

    fun cycleThemeMode() {
        val current = appearanceState.value.themeMode
        val next = when (current) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.AUTO -> ThemeMode.DARK
        }
        setThemeMode(next)
    }

    fun cycleFontOption() = updateAppearance {
        val next = if (it.fontOption == AppFontOption.PLUS_JAKARTA_SANS) {
            AppFontOption.SYSTEM_DEFAULT
        } else {
            AppFontOption.PLUS_JAKARTA_SANS
        }
        it.copy(fontOption = next)
    }

    fun selectWallpaperPreset(preset: WallpaperPreset) = updateAppearance {
        it.copy(wallpaperPreset = preset, customWallpaperUri = null)
    }

    fun setCustomWallpaperUri(uri: Uri?) = updateAppearance {
        it.copy(customWallpaperUri = uri?.toString())
    }

    fun selectGlassStyle(style: GlassStyle) = updateAppearance {
        when (style) {
            GlassStyle.FROSTED -> it.copy(glassStyle = style, glassBlurDp = 36f, glassOpacity = 0.20f, liquidRefraction = 0.85f)
            GlassStyle.SOFT_LIQUID -> it.copy(glassStyle = style, glassBlurDp = 26f, glassOpacity = 0.14f, liquidRefraction = 0.92f)
            GlassStyle.CLEAR_LIQUID -> it.copy(glassStyle = style, glassBlurDp = 12f, glassOpacity = 0.10f, liquidRefraction = 1.0f)
        }
    }

    fun setLiquidRefraction(value: Float) = updateAppearance { it.copy(liquidRefraction = value) }
    fun setGlassBlurDp(value: Float) = updateAppearance { it.copy(glassBlurDp = value) }
    fun setGlassOpacity(value: Float) = updateAppearance { it.copy(glassOpacity = value) }

    private fun updateAppearance(transform: (AppearanceState) -> AppearanceState) {
        val updated = transform(appearanceState.value)
        viewModelScope.launch {
            settingsRepo.saveAppearance(updated)
        }
    }

    private fun Track.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(albumArtUri)
            .build()

        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(metadata)
            .build()
    }

    override fun onCleared() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
