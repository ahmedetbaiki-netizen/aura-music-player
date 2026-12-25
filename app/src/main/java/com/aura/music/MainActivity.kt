package com.aura.music

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aura.music.ui.AuraTab
import com.aura.music.ui.AuraViewModel
import com.aura.music.ui.components.AuraAmbientBackground
import com.aura.music.ui.components.AuraBottomNavBar
import com.aura.music.ui.components.LiquidGlassCard
import com.aura.music.ui.screens.AppearanceScreen
import com.aura.music.ui.screens.EffectsScreen
import com.aura.music.ui.screens.LocalLibrarySheet
import com.aura.music.ui.screens.PlayerScreen
import com.aura.music.ui.theme.AuraColors
import com.aura.music.ui.theme.AuraTheme
import com.aura.music.ui.theme.LocalAuraPalette

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AuraViewModel = viewModel()
            val appearance by viewModel.appearanceState.collectAsState()
            val effects by viewModel.audioEffectsState.collectAsState()
            val playback by viewModel.playbackState.collectAsState()
            val activeTab by viewModel.activeTab.collectAsState()
            val showLibrary by viewModel.showLibrarySheet.collectAsState()

            AuraTheme(appearance = appearance) {
                AuraRootScreen(
                    viewModel = viewModel,
                    appearance = appearance,
                    effects = effects,
                    playback = playback,
                    activeTab = activeTab,
                    showLibrary = showLibrary
                )
            }
        }
    }
}

@Composable
private fun AuraRootScreen(
    viewModel: AuraViewModel,
    appearance: com.aura.music.data.model.AppearanceState,
    effects: com.aura.music.data.model.AudioEffectsState,
    playback: com.aura.music.ui.PlaybackUiState,
    activeTab: AuraTab,
    showLibrary: Boolean
) {
    val context = LocalContext.current
    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val permissionsToRequest = remember {
        buildList {
            add(audioPermission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val audioGranted = results[audioPermission] == true ||
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        hasAudioPermission = audioGranted
        if (audioGranted) {
            viewModel.scanLocalSongs()
        } else {
            permissionDeniedOnce = true
        }
    }

    LaunchedEffect(hasAudioPermission) {
        if (hasAudioPermission) {
            viewModel.scanLocalSongs()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuraAmbientBackground(appearance = appearance)

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = activeTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        AuraTab.PLAYER -> PlayerScreen(
                            playback = playback,
                            effects = effects,
                            onSearchClick = { viewModel.setShowLibrarySheet(true) },
                            onThemeToggleClick = { viewModel.cycleThemeMode() },
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onSeekTo = { viewModel.seekTo(it) },
                            onNext = { viewModel.nextTrack() },
                            onPrevious = { viewModel.previousTrack() },
                            onToggleShuffle = { viewModel.toggleShuffle() },
                            onCycleRepeat = { viewModel.cycleRepeatMode() },
                            onNightcoreQuickTap = {
                                viewModel.toggleNightcore(!effects.nightcoreEnabled)
                            },
                            onSlowedReverbQuickTap = {
                                viewModel.toggleSlowedReverb(!effects.slowedReverbEnabled)
                            },
                            onEqualizerQuickTap = { viewModel.selectTab(AuraTab.EFFECTS) },
                            onLibraryQuickTap = { viewModel.setShowLibrarySheet(true) },
                            onAudioSearchQuickTap = { viewModel.setShowLibrarySheet(true) }
                        )

                        AuraTab.EFFECTS -> EffectsScreen(
                            effects = effects,
                            onBack = { viewModel.selectTab(AuraTab.PLAYER) },
                            onToggleNightcore = { viewModel.toggleNightcore(it) },
                            onToggleSlowedReverb = { viewModel.toggleSlowedReverb(it) },
                            onUpdateEffects = { viewModel.updateEffects(it) },
                            onReset = { viewModel.resetEffects() }
                        )

                        AuraTab.APPEARANCE -> AppearanceScreen(
                            appearance = appearance,
                            onBack = { viewModel.selectTab(AuraTab.PLAYER) },
                            onSelectTheme = { viewModel.setThemeMode(it) },
                            onCycleFont = { viewModel.cycleFontOption() },
                            onSelectWallpaper = { viewModel.selectWallpaperPreset(it) },
                            onCustomWallpaperPicked = { viewModel.setCustomWallpaperUri(it) },
                            onSelectGlassStyle = { viewModel.selectGlassStyle(it) },
                            onRefractionChange = { viewModel.setLiquidRefraction(it) },
                            onBlurChange = { viewModel.setGlassBlurDp(it) },
                            onOpacityChange = { viewModel.setGlassOpacity(it) }
                        )
                    }
                }

                // Floating Pill Bottom Navigation
                AuraBottomNavBar(
                    activeTab = activeTab,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }

        // Local Songs Searchable Modal
        AnimatedVisibility(
            visible = showLibrary,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LocalLibrarySheet(
                tracks = playback.tracks,
                currentTrack = playback.currentTrack,
                searchQuery = playback.searchQuery,
                isScanning = playback.isScanning,
                onSearchChange = { viewModel.updateSearchQuery(it) },
                onTrackSelected = { viewModel.playTrack(it) },
                onRescan = { viewModel.scanLocalSongs() },
                onDismiss = { viewModel.setShowLibrarySheet(false) }
            )
        }

        // Sleek Liquid-Glass Permission Dialog on First Launch / When Not Granted
        AnimatedVisibility(
            visible = !hasAudioPermission,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            AudioPermissionGlassDialog(
                deniedOnce = permissionDeniedOnce,
                onGrantClick = { permissionLauncher.launch(permissionsToRequest) },
                onOpenSettingsClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
private fun AudioPermissionGlassDialog(
    deniedOnce: Boolean,
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    val palette = LocalAuraPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 32.dp,
            contentPadding = 24.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(AuraColors.NeonPink, AuraColors.NeonViolet)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Access Your Local Music",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Aura needs audio permission to scan and play downloaded songs stored on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (deniedOnce) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .clickable(onClick = onOpenSettingsClick)
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "App Settings",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(AuraColors.DeepViolet, AuraColors.NeonPink)
                                )
                            )
                            .clickable(onClick = onGrantClick)
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (deniedOnce) "Try Again" else "Allow Audio",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
