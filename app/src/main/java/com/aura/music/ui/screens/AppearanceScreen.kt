package com.aura.music.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.music.data.model.AppearanceState
import com.aura.music.data.model.GlassStyle
import com.aura.music.data.model.ThemeMode
import com.aura.music.data.model.WallpaperPreset
import com.aura.music.ui.components.AuraGlowSlider
import com.aura.music.ui.components.GlassCircleButton
import com.aura.music.ui.components.LiquidGlassCard
import com.aura.music.ui.theme.AuraColors
import com.aura.music.ui.theme.LocalAuraPalette
import kotlin.math.roundToInt

@Composable
fun AppearanceScreen(
    appearance: AppearanceState,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onCycleFont: () -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onCustomWallpaperPicked: (android.net.Uri?) -> Unit,
    onSelectGlassStyle: (GlassStyle) -> Unit,
    onRefractionChange: (Float) -> Unit,
    onBlurChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCustomWallpaperPicked(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 110.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // THEME Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "THEME",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.10f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = appearance.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(
                                            listOf(AuraColors.DeepViolet, AuraColors.NeonPink)
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, Color.Transparent)
                                        )
                                    }
                                )
                                .clickable { onSelectTheme(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else palette.textMuted
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // App Font Card
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onCycleFont),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "App Font",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = appearance.fontOption.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aa",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // WALLPAPER Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "WALLPAPER",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WallpaperPreset.entries.forEach { preset ->
                        val selected = appearance.customWallpaperUri == null &&
                            appearance.wallpaperPreset == preset
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(preset.colors.map { Color(it) })
                                )
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.30f),
                                    shape = CircleShape
                                )
                                .clickable { onSelectWallpaper(preset) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = preset.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "Choose image",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (appearance.customWallpaperUri != null) {
                            "Custom image active · Change"
                        } else {
                            "Choose image"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GLASS STYLE Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "GLASS STYLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassStyle.entries.forEach { style ->
                        val selected = appearance.glassStyle == style
                        val previewAlpha = when (style) {
                            GlassStyle.FROSTED -> 0.28f
                            GlassStyle.SOFT_LIQUID -> 0.18f
                            GlassStyle.CLEAR_LIQUID -> 0.08f
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = previewAlpha))
                                .border(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) AuraColors.NeonPink else Color.White.copy(alpha = 0.24f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectGlassStyle(style) }
                                .padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GLASS CONTROLS Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "GLASS CONTROLS",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                GlassControlSlider(
                    label = "Liquid refraction",
                    valueText = "${(appearance.liquidRefraction * 100).roundToInt()}%",
                    value = appearance.liquidRefraction,
                    valueRange = 0f..1f,
                    onValueChange = onRefractionChange
                )
                GlassControlSlider(
                    label = "Glass blur",
                    valueText = "${appearance.glassBlurDp.roundToInt()} dp",
                    value = appearance.glassBlurDp,
                    valueRange = 0f..60f,
                    onValueChange = onBlurChange
                )
                GlassControlSlider(
                    label = "Glass opacity",
                    valueText = "${(appearance.glassOpacity * 100).roundToInt()}%",
                    value = appearance.glassOpacity,
                    valueRange = 0f..0.50f,
                    onValueChange = onOpacityChange,
                    isLast = true
                )
            }
        }
    }
}

@Composable
private fun GlassControlSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    isLast: Boolean = false
) {
    val palette = LocalAuraPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        AuraGlowSlider(
            value = value,
            valueRange = valueRange,
            onValueChange = onValueChange
        )
        if (!isLast) {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
