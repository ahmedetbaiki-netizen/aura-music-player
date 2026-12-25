package com.aura.music.data.model

import android.net.Uri

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: Uri,
    val albumArtUri: Uri?,
    val mimeType: String = "audio/*"
)

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    AUTO("Auto")
}

enum class GlassStyle(val label: String) {
    FROSTED("Frosted"),
    SOFT_LIQUID("Soft Liquid"),
    CLEAR_LIQUID("Clear Liquid")
}

enum class AppFontOption(val label: String) {
    PLUS_JAKARTA_SANS("Plus Jakarta Sans"),
    SYSTEM_DEFAULT("System Sans")
}

enum class WallpaperPreset(
    val id: String,
    val label: String,
    val colors: List<Long>
) {
    SUNSET_EMBER("ember", "Ember", listOf(0xFF4A0E1C, 0xFFB91C1C, 0xFFEA580C, 0xFF1F0812)),
    OCEAN_BLUE("blue", "Cobalt", listOf(0xFF0A1638, 0xFF1D4ED8, 0xFF3B82F6, 0xFF070E24)),
    ARCTIC_CYAN("cyan", "Cyan", listOf(0xFF062C38, 0xFF0891B2, 0xFF22D3EE, 0xFF041923)),
    GRAPHITE_GREY("grey", "Graphite", listOf(0xFF18181B, 0xFF3F3F46, 0xFF52525B, 0xFF09090B)),
    EMERALD_GREEN("green", "Emerald", listOf(0xFF052E16, 0xFF059669, 0xFF10B981, 0xFF02180C)),
    AURA_PURPLE("purple", "Aura", listOf(0xFF1E0B36, 0xFF4C1D95, 0xFF9D174D, 0xFF120724))
}

data class AudioEffectsState(
    val nightcoreEnabled: Boolean = false,
    val slowedReverbEnabled: Boolean = false,
    val bassBoost: Float = 0.40f,       // 0f..1f (default 40%)
    val virtualizer: Float = 0.30f,     // 0f..1f (default 30%)
    val reverb: Float = 0.25f,          // 0f..1f (default 25%)
    val pitchSemitones: Float = 0f,     // -12f..12f (default 0)
    val speed: Float = 1.00f            // 0.50f..2.00f (default 1.00x)
)

data class AppearanceState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val fontOption: AppFontOption = AppFontOption.PLUS_JAKARTA_SANS,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURA_PURPLE,
    val customWallpaperUri: String? = null,
    val glassStyle: GlassStyle = GlassStyle.FROSTED,
    val liquidRefraction: Float = 0.85f, // 0f..1f (default 85%)
    val glassBlurDp: Float = 36f,        // 0f..60f (default 36 dp)
    val glassOpacity: Float = 0.20f      // 0f..0.50f (default 20%)
)
