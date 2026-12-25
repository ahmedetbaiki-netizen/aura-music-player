package com.aura.music.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aura.music.R
import com.aura.music.data.model.AppFontOption
import com.aura.music.data.model.AppearanceState
import com.aura.music.data.model.ThemeMode

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

object AuraColors {
    val NeonPink = Color(0xFFEC4899)
    val NeonViolet = Color(0xFFA855F7)
    val DeepViolet = Color(0xFF7C3AED)
    val LavenderPrimary = Color(0xFFD8C7FF)
    val LavenderMuted = Color(0xFFB8A8D9)
    val PastelOrange = Color(0xFFFB923C)
    val PastelBlue = Color(0xFF60A5FA)
    val PastelPurple = Color(0xFFC084FC)
    val PastelYellow = Color(0xFFFACC15)
    val PastelGreen = Color(0xFF4ADE80)
}

data class AuraPalette(
    val isDark: Boolean,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val glassTint: Color
)

val LocalAuraAppearance = staticCompositionLocalOf { AppearanceState() }
val LocalAuraPalette = staticCompositionLocalOf {
    AuraPalette(
        isDark = true,
        textPrimary = Color.White,
        textSecondary = AuraColors.LavenderPrimary,
        textMuted = AuraColors.LavenderMuted,
        glassTint = Color.White
    )
}

private val DarkScheme = darkColorScheme(
    primary = AuraColors.NeonViolet,
    secondary = AuraColors.NeonPink,
    background = Color(0xFF0E061A),
    surface = Color(0xFF1A0D2E),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightScheme = lightColorScheme(
    primary = AuraColors.DeepViolet,
    secondary = AuraColors.NeonPink,
    background = Color(0xFFF3ECFF),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF180C2E),
    onSurface = Color(0xFF180C2E)
)

fun buildAuraTypography(fontOption: AppFontOption): Typography {
    val family = if (fontOption == AppFontOption.PLUS_JAKARTA_SANS) {
        PlusJakartaSans
    } else {
        FontFamily.SansSerif
    }
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp
        )
    )
}

@Composable
fun AuraTheme(
    appearance: AppearanceState,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearance.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> systemDark
    }

    val palette = if (useDark) {
        AuraPalette(
            isDark = true,
            textPrimary = Color.White,
            textSecondary = AuraColors.LavenderPrimary,
            textMuted = AuraColors.LavenderMuted,
            glassTint = Color.White
        )
    } else {
        AuraPalette(
            isDark = false,
            textPrimary = Color(0xFF190E2E),
            textSecondary = Color(0xFF3E2B66),
            textMuted = Color(0xFF5D4B82),
            glassTint = Color.White
        )
    }

    CompositionLocalProvider(
        LocalAuraAppearance provides appearance,
        LocalAuraPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = if (useDark) DarkScheme else LightScheme,
            typography = buildAuraTypography(appearance.fontOption),
            content = content
        )
    }
}
