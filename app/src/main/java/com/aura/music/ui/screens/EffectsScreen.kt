package com.aura.music.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aura.music.data.model.AudioEffectsState
import com.aura.music.ui.components.AuraGlassSwitch
import com.aura.music.ui.components.AuraGlowSlider
import com.aura.music.ui.components.GlassCircleButton
import com.aura.music.ui.components.LiquidGlassCard
import com.aura.music.ui.theme.AuraColors
import com.aura.music.ui.theme.LocalAuraPalette
import kotlin.math.roundToInt

@Composable
fun EffectsScreen(
    effects: AudioEffectsState,
    onBack: () -> Unit,
    onToggleNightcore: (Boolean) -> Unit,
    onToggleSlowedReverb: (Boolean) -> Unit,
    onUpdateEffects: (AudioEffectsState) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current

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
                text = "Audio Effects",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Preset Card 1: Nightcore
        PresetToggleCard(
            title = "Nightcore",
            subtitle = "Faster speed · higher pitch",
            icon = Icons.Rounded.Bolt,
            accent = AuraColors.PastelOrange,
            checked = effects.nightcoreEnabled,
            onCheckedChange = onToggleNightcore
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Preset Card 2: Slowed + Reverb
        PresetToggleCard(
            title = "Slowed + Reverb",
            subtitle = "Lower speed · wide hall echo",
            icon = Icons.Rounded.WaterDrop,
            accent = AuraColors.PastelBlue,
            checked = effects.slowedReverbEnabled,
            onCheckedChange = onToggleSlowedReverb
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Fine Tune Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = 20.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FINE TUNE",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                EffectSliderRow(
                    label = "Bass boost",
                    valueText = "${(effects.bassBoost * 100).roundToInt()}%",
                    value = effects.bassBoost,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdateEffects(effects.copy(bassBoost = it)) }
                )

                EffectSliderRow(
                    label = "Virtualizer · 8D",
                    valueText = "${(effects.virtualizer * 100).roundToInt()}%",
                    value = effects.virtualizer,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdateEffects(effects.copy(virtualizer = it)) }
                )

                EffectSliderRow(
                    label = "Reverb",
                    valueText = "${(effects.reverb * 100).roundToInt()}%",
                    value = effects.reverb,
                    valueRange = 0f..1f,
                    onValueChange = { onUpdateEffects(effects.copy(reverb = it)) }
                )

                val pitchInt = effects.pitchSemitones.roundToInt()
                val pitchLabel = if (pitchInt > 0) "+$pitchInt st" else "$pitchInt st"
                EffectSliderRow(
                    label = "Pitch",
                    valueText = pitchLabel,
                    value = effects.pitchSemitones,
                    valueRange = -12f..12f,
                    onValueChange = {
                        onUpdateEffects(
                            effects.copy(
                                pitchSemitones = it,
                                nightcoreEnabled = false,
                                slowedReverbEnabled = false
                            )
                        )
                    }
                )

                EffectSliderRow(
                    label = "Speed",
                    valueText = "%.2fx".format(effects.speed),
                    value = effects.speed,
                    valueRange = 0.50f..2.00f,
                    onValueChange = {
                        onUpdateEffects(
                            effects.copy(
                                speed = it,
                                nightcoreEnabled = false,
                                slowedReverbEnabled = false
                            )
                        )
                    },
                    isLast = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Effects are applied live through the audio graph.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PresetToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalAuraPalette.current
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMuted
                    )
                }
            }
            AuraGlassSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun EffectSliderRow(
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
