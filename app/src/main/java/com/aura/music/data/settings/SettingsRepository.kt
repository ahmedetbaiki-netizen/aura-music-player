package com.aura.music.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aura.music.data.model.AppFontOption
import com.aura.music.data.model.AppearanceState
import com.aura.music.data.model.AudioEffectsState
import com.aura.music.data.model.GlassStyle
import com.aura.music.data.model.ThemeMode
import com.aura.music.data.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraDataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val LIQUID_REFRACTION = floatPreferencesKey("liquid_refraction")
        val GLASS_BLUR_DP = floatPreferencesKey("glass_blur_dp")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")

        val NIGHTCORE = booleanPreferencesKey("fx_nightcore")
        val SLOWED_REVERB = booleanPreferencesKey("fx_slowed_reverb")
        val BASS_BOOST = floatPreferencesKey("fx_bass_boost")
        val VIRTUALIZER = floatPreferencesKey("fx_virtualizer")
        val REVERB = floatPreferencesKey("fx_reverb")
        val PITCH_SEMITONES = floatPreferencesKey("fx_pitch_semitones")
        val SPEED = floatPreferencesKey("fx_speed")
    }

    val appearanceFlow: Flow<AppearanceState> = context.auraDataStore.data.map { prefs ->
        AppearanceState(
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.DARK,
            fontOption = prefs[Keys.FONT_OPTION]?.let { name ->
                AppFontOption.entries.firstOrNull { it.name == name }
            } ?: AppFontOption.PLUS_JAKARTA_SANS,
            wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { id ->
                WallpaperPreset.entries.firstOrNull { it.id == id }
            } ?: WallpaperPreset.AURA_PURPLE,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            glassStyle = prefs[Keys.GLASS_STYLE]?.let { name ->
                GlassStyle.entries.firstOrNull { it.name == name }
            } ?: GlassStyle.FROSTED,
            liquidRefraction = prefs[Keys.LIQUID_REFRACTION] ?: 0.85f,
            glassBlurDp = prefs[Keys.GLASS_BLUR_DP] ?: 36f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.20f
        )
    }

    val audioEffectsFlow: Flow<AudioEffectsState> = context.auraDataStore.data.map { prefs ->
        AudioEffectsState(
            nightcoreEnabled = prefs[Keys.NIGHTCORE] ?: false,
            slowedReverbEnabled = prefs[Keys.SLOWED_REVERB] ?: false,
            bassBoost = prefs[Keys.BASS_BOOST] ?: 0.40f,
            virtualizer = prefs[Keys.VIRTUALIZER] ?: 0.30f,
            reverb = prefs[Keys.REVERB] ?: 0.25f,
            pitchSemitones = prefs[Keys.PITCH_SEMITONES] ?: 0f,
            speed = prefs[Keys.SPEED] ?: 1.00f
        )
    }

    suspend fun saveAppearance(state: AppearanceState) {
        context.auraDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = state.themeMode.name
            prefs[Keys.FONT_OPTION] = state.fontOption.name
            prefs[Keys.WALLPAPER_PRESET] = state.wallpaperPreset.id
            if (state.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = state.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.GLASS_STYLE] = state.glassStyle.name
            prefs[Keys.LIQUID_REFRACTION] = state.liquidRefraction
            prefs[Keys.GLASS_BLUR_DP] = state.glassBlurDp
            prefs[Keys.GLASS_OPACITY] = state.glassOpacity
        }
    }

    suspend fun saveAudioEffects(state: AudioEffectsState) {
        context.auraDataStore.edit { prefs ->
            prefs[Keys.NIGHTCORE] = state.nightcoreEnabled
            prefs[Keys.SLOWED_REVERB] = state.slowedReverbEnabled
            prefs[Keys.BASS_BOOST] = state.bassBoost
            prefs[Keys.VIRTUALIZER] = state.virtualizer
            prefs[Keys.REVERB] = state.reverb
            prefs[Keys.PITCH_SEMITONES] = state.pitchSemitones
            prefs[Keys.SPEED] = state.speed
        }
    }
}
