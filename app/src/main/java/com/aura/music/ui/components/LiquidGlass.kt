package com.aura.music.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aura.music.data.model.AppearanceState
import com.aura.music.data.model.GlassStyle
import com.aura.music.ui.AuraTab
import com.aura.music.ui.theme.AuraColors
import com.aura.music.ui.theme.LocalAuraAppearance
import com.aura.music.ui.theme.LocalAuraPalette
import kotlin.math.roundToInt

/**
 * Ambient liquid gradient / custom image wallpaper behind all screens.
 */
@Composable
fun AuraAmbientBackground(
    appearance: AppearanceState,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val transition = rememberInfiniteTransition(label = "aura_bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (!appearance.customWallpaperUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(appearance.customWallpaperUri),
                contentDescription = "Custom Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .let {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            it.blur(18.dp, BlurredEdgeTreatment.Rectangle)
                        } else {
                            it
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (palette.isDark) Color(0x880B0418) else Color(0x55FFFFFF)
                    )
            )
        } else {
            val colors = appearance.wallpaperPreset.colors.map { Color(it) }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = colors,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )

                // Soft liquid aurora orbs
                val orb1Center = Offset(
                    x = size.width * (0.2f + 0.15f * drift),
                    y = size.height * (0.18f + 0.08f * drift)
                )
                val orb2Center = Offset(
                    x = size.width * (0.85f - 0.18f * drift),
                    y = size.height * (0.72f - 0.1f * drift)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.getOrElse(2) { AuraColors.NeonPink }.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = orb1Center
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.getOrElse(1) { AuraColors.NeonViolet }.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = orb2Center
                )

                if (!palette.isDark) {
                    drawRect(Color.White.copy(alpha = 0.48f))
                }
            }
        }
    }
}

/**
 * Core Liquid Glassmorphism container driven live by AppearanceState:
 * - Translucent glass fill scaled by glassOpacity & glassStyle
 * - Optional frosted backdrop blur on API 31+ (with clean fallback on API 24-30)
 * - 1px luminous specular border gradient & liquid refraction edge highlight
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    contentPadding: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val appearance = LocalAuraAppearance.current
    val palette = LocalAuraPalette.current

    val styleOpacityBoost = when (appearance.glassStyle) {
        GlassStyle.FROSTED -> 1.0f
        GlassStyle.SOFT_LIQUID -> 0.80f
        GlassStyle.CLEAR_LIQUID -> 0.55f
    }
    val effectiveOpacity = (appearance.glassOpacity * styleOpacityBoost).coerceIn(0.04f, 0.55f)
    val refraction = appearance.liquidRefraction.coerceIn(0f, 1f)
    val blurDp = appearance.glassBlurDp.coerceIn(0f, 60f).dp

    val baseFill = if (palette.isDark) {
        Color.White.copy(alpha = effectiveOpacity)
    } else {
        Color.White.copy(alpha = (effectiveOpacity + 0.35f).coerceAtMost(0.75f))
    }

    val specularBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f + 0.45f * refraction),
            AuraColors.LavenderPrimary.copy(alpha = 0.12f + 0.18f * refraction),
            Color.White.copy(alpha = 0.08f + 0.15f * refraction)
        )
    )

    val refractionSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.10f * refraction),
            Color.Transparent,
            AuraColors.NeonViolet.copy(alpha = 0.05f * refraction)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, brush = specularBrush, shape = shape)
    ) {
        // Frosted layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 1.dp) {
                        it.blur(blurDp * 0.45f, BlurredEdgeTreatment.Rectangle)
                    } else {
                        it
                    }
                }
                .background(baseFill)
                .background(refractionSheen)
        )

        Box(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlassCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val appearance = LocalAuraAppearance.current
    val refraction = appearance.liquidRefraction.coerceIn(0f, 1f)
    val opacity = appearance.glassOpacity.coerceIn(0.08f, 0.45f)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = opacity))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.3f + 0.4f * refraction),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Custom glowing neon violet/pink slider with white luminous thumb.
 */
@Composable
fun AuraGlowSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier
) {
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var widthPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val f = (offset.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val f = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackHeight = 6.dp.toPx()
            val centerY = size.height / 2f
            val thumbRadius = 9.dp.toPx()
            val usableWidth = (size.width - thumbRadius * 2).coerceAtLeast(1f)
            val thumbX = thumbRadius + usableWidth * fraction

            // Inactive translucent track
            drawRoundRect(
                color = Color.White.copy(alpha = 0.18f),
                topLeft = Offset(thumbRadius, centerY - trackHeight / 2f),
                size = Size(usableWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // Active neon gradient track
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(AuraColors.DeepViolet, AuraColors.NeonViolet, AuraColors.NeonPink)
                ),
                topLeft = Offset(thumbRadius, centerY - trackHeight / 2f),
                size = Size((thumbX - thumbRadius).coerceAtLeast(0f), trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // Outer glow around thumb
            drawCircle(
                color = AuraColors.NeonPink.copy(alpha = 0.35f),
                radius = thumbRadius * 1.6f,
                center = Offset(thumbX, centerY)
            )

            // White thumb
            drawCircle(
                color = Color.White,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
        }
    }
}

@Composable
fun AuraGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AuraColors.NeonViolet else Color.White.copy(alpha = 0.18f),
        label = "switch_track"
    )
    val thumbOffsetX by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        label = "switch_thumb"
    )

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetX.roundToPx(), 0) }
                .size(22.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Floating pill-shaped Liquid Glass bottom navigation bar with 3 tabs:
 * Player, Effects, Appearance.
 */
@Composable
fun AuraBottomNavBar(
    activeTab: AuraTab,
    onSelectTab: (AuraTab) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        cornerRadius = 32.dp,
        contentPadding = 6.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavPillItem(
                label = "Player",
                icon = Icons.Rounded.MusicNote,
                selected = activeTab == AuraTab.PLAYER,
                onClick = { onSelectTab(AuraTab.PLAYER) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = "Effects",
                icon = Icons.Rounded.AutoAwesome,
                selected = activeTab == AuraTab.EFFECTS,
                onClick = { onSelectTab(AuraTab.EFFECTS) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = "Appearance",
                icon = Icons.Rounded.Palette,
                selected = activeTab == AuraTab.APPEARANCE,
                onClick = { onSelectTab(AuraTab.APPEARANCE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(
                AuraColors.DeepViolet.copy(alpha = 0.70f),
                AuraColors.NeonPink.copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else palette.textMuted,
            modifier = Modifier.padding(start = 6.dp),
            maxLines = 1
        )
    }
}
