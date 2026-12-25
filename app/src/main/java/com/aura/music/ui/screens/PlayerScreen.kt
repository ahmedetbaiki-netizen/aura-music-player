package com.aura.music.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.aura.music.data.model.AudioEffectsState
import com.aura.music.data.model.RepeatMode as AuraRepeatMode
import com.aura.music.ui.PlaybackUiState
import com.aura.music.ui.components.AuraGlowSlider
import com.aura.music.ui.components.GlassCircleButton
import com.aura.music.ui.components.LiquidGlassCard
import com.aura.music.ui.theme.AuraColors
import com.aura.music.ui.theme.LocalAuraPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun PlayerScreen(
    playback: PlaybackUiState,
    effects: AudioEffectsState,
    onSearchClick: () -> Unit,
    onThemeToggleClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onNightcoreQuickTap: () -> Unit,
    onSlowedReverbQuickTap: () -> Unit,
    onEqualizerQuickTap: () -> Unit,
    onLibraryQuickTap: () -> Unit,
    onAudioSearchQuickTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val track = playback.currentTrack

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableFloatStateOf(0f) }

    val duration = playback.durationMs.coerceAtLeast(1L)
    val displayPosition = if (isScrubbing) scrubPositionMs.toLong() else playback.positionMs
    val remaining = (duration - displayPosition).coerceAtLeast(0L)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(AuraColors.NeonPink, AuraColors.NeonViolet, AuraColors.DeepViolet)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Aura Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Aura",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCircleButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Songs",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                GlassCircleButton(onClick = onThemeToggleClick) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Toggle Theme",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Album Art with Glass Border & Inner Circular Ring
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1f)
                .shadow(24.dp, RoundedCornerShape(32.dp), ambientColor = AuraColors.NeonViolet)
                .clip(RoundedCornerShape(32.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            AuraColors.NeonViolet.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.15f)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (track?.albumArtUri != null) {
                SubcomposeAsyncImage(
                    model = track.albumArtUri,
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = { AlbumArtFallback(isPlaying = playback.isPlaying) },
                    loading = { AlbumArtFallback(isPlaying = playback.isPlaying) }
                )
            } else {
                AlbumArtFallback(isPlaying = playback.isPlaying)
            }

            // Inner circular glass ring
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.22f))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.15f))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // HI-FI Pill Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "• HI-FI · 48 KHZ",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                letterSpacing = 1.1.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Song Title & Artist
        Text(
            text = track?.title ?: "No Local Track Selected",
            style = MaterialTheme.typography.headlineMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = track?.artist ?: if (playback.tracks.isEmpty()) "Tap Library below to load songs" else "Ready to play",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Seek Bar & Timestamps
        AuraGlowSlider(
            value = displayPosition.toFloat().coerceIn(0f, duration.toFloat()),
            valueRange = 0f..duration.toFloat(),
            onValueChange = { newVal ->
                isScrubbing = true
                scrubPositionMs = newVal
                onSeekTo(newVal.toLong())
                isScrubbing = false
            }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(displayPosition),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted
            )
            Text(
                text = "-${formatTime(remaining)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Controls Row: Shuffle, Previous, Play/Pause, Next, Repeat
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = "Shuffle",
                tint = if (playback.shuffleEnabled) AuraColors.NeonPink else palette.textMuted,
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onToggleShuffle)
            )

            GlassCircleButton(onClick = onPrevious, size = 48.dp) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Large Glowing White Play/Pause Circle
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        ambientColor = AuraColors.NeonViolet,
                        spotColor = AuraColors.NeonPink
                    )
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playback.isPlaying) "Pause" else "Play",
                    tint = Color(0xFF1E0B36),
                    modifier = Modifier.size(36.dp)
                )
            }

            GlassCircleButton(onClick = onNext, size = 48.dp) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Icon(
                imageVector = if (playback.repeatMode == AuraRepeatMode.ONE) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                },
                contentDescription = "Repeat",
                tint = if (playback.repeatMode != AuraRepeatMode.OFF) AuraColors.NeonPink else palette.textMuted,
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onCycleRepeat)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5 Quick Categories Squircle Glass Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickCategoryTile(
                label = "Nightcore",
                icon = Icons.Rounded.Bolt,
                accentColor = AuraColors.PastelOrange,
                active = effects.nightcoreEnabled,
                onClick = onNightcoreQuickTap,
                modifier = Modifier.weight(1f)
            )
            QuickCategoryTile(
                label = "Slowed",
                icon = Icons.Rounded.WaterDrop,
                accentColor = AuraColors.PastelBlue,
                active = effects.slowedReverbEnabled,
                onClick = onSlowedReverbQuickTap,
                modifier = Modifier.weight(1f)
            )
            QuickCategoryTile(
                label = "Equalizer",
                icon = Icons.Rounded.Tune,
                accentColor = AuraColors.PastelPurple,
                active = false,
                onClick = onEqualizerQuickTap,
                modifier = Modifier.weight(1f)
            )
            QuickCategoryTile(
                label = "Songs",
                icon = Icons.Rounded.LibraryMusic,
                accentColor = AuraColors.PastelYellow,
                active = false,
                onClick = onLibraryQuickTap,
                modifier = Modifier.weight(1f)
            )
            QuickCategoryTile(
                label = "Search",
                icon = Icons.Rounded.GraphicEq,
                accentColor = AuraColors.PastelGreen,
                active = false,
                onClick = onAudioSearchQuickTap,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Bottom Real-Time Visualizer
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            cornerRadius = 22.dp,
            contentPadding = 12.dp
        ) {
            AudioVisualizerBars(
                isPlaying = playback.isPlaying,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun AlbumArtFallback(isPlaying: Boolean) {
    val transition = rememberInfiniteTransition(label = "art_fallback")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isPlaying) 3500 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "art_shift"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF3B0764),
                        Color(0xFF7C3AED).copy(alpha = 0.7f + 0.3f * shift),
                        Color(0xFFEC4899)
                    )
                )
            )
    )
}

@Composable
private fun QuickCategoryTile(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    LiquidGlassCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .let {
                if (active) {
                    it.border(1.5.dp, accentColor, RoundedCornerShape(18.dp))
                } else {
                    it
                }
            },
        cornerRadius = 18.dp,
        contentPadding = 8.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AudioVisualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "viz")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "viz_phase"
    )

    Canvas(modifier = modifier) {
        val barCount = 28
        val spacing = size.width / barCount
        val barWidth = spacing * 0.52f
        val maxH = size.height

        for (i in 0 until barCount) {
            val wave = abs(sin(phase + i * 0.45f))
            val secondary = abs(sin(phase * 1.7f - i * 0.3f))
            val amplitude = if (isPlaying) {
                (0.22f + 0.78f * (wave * 0.65f + secondary * 0.35f))
            } else {
                0.18f + 0.08f * wave
            }
            val barHeight = (maxH * amplitude).coerceAtLeast(6.dp.toPx())
            val x = i * spacing + (spacing - barWidth) / 2f
            val y = (maxH - barHeight) / 2f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(AuraColors.NeonPink, AuraColors.NeonViolet, AuraColors.DeepViolet)
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
