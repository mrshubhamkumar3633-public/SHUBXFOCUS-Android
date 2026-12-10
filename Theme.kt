package com.shubxfocus.app.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.shubxfocus.app.R

enum class AppThemeType(val key: String, @StringRes val label: Int, val swatch: Color) {
    DARK("dark", R.string.theme_dark, GoldNeon),
    LIGHT("light", R.string.theme_light, LightGold),
    GOLD("gold", R.string.theme_gold, GoldBright),
    BLUE("blue", R.string.theme_blue, ElectricBlue),
    PURPLE("purple", R.string.theme_purple, PurpleNeon);

    companion object {
        /** Unknown or missing values fall back to the brand default (Dark Gold). */
        fun fromKey(key: String?): AppThemeType = entries.firstOrNull { it.key == key } ?: DARK
    }
}

/** Extra brand colours not covered by Material's ColorScheme. */
data class NeonColors(val glow: Color, val glass: Color, val glassBorder: Color)

val LocalNeon = staticCompositionLocalOf { NeonColors(GoldNeon, Surface2, GoldNeon) }

private fun neonDark(accent: Color, bg: Color = Black, surface: Color = Surface1, card: Color = Surface2) =
    darkColorScheme(
        primary = accent, onPrimary = Black,
        secondary = accent, onSecondary = Black,
        background = bg, onBackground = OnDark,
        surface = surface, onSurface = OnDark,
        surfaceVariant = card, onSurfaceVariant = OnDarkMuted,
        outline = accent.copy(alpha = 0.5f),
    )

private val LightScheme = lightColorScheme(
    primary = LightGold, onPrimary = Color.White,
    background = LightBg, onBackground = Color(0xFF1A1A1A),
    surface = LightSurface, onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF1ECDD), onSurfaceVariant = Color(0xFF5A5546),
)

@Composable
fun ShubXFocusTheme(themeType: AppThemeType, content: @Composable () -> Unit) {
    val scheme = when (themeType) {
        AppThemeType.DARK -> neonDark(GoldNeon)
        AppThemeType.LIGHT -> LightScheme
        AppThemeType.GOLD -> neonDark(GoldBright, bg = Color(0xFF000000), card = Color(0xFF1C1708))
        AppThemeType.BLUE -> neonDark(ElectricBlue, bg = Color(0xFF03070D), surface = Color(0xFF0A111B), card = Color(0xFF111B2A))
        AppThemeType.PURPLE -> neonDark(PurpleNeon, bg = Color(0xFF07030D), surface = Color(0xFF110A1B), card = Color(0xFF1B1128))
    }
    val isLight = themeType == AppThemeType.LIGHT
    val neon = NeonColors(
        glow = scheme.primary.copy(alpha = if (isLight) 0.15f else 0.35f),
        glass = scheme.surfaceVariant.copy(alpha = if (isLight) 0.9f else 0.7f),
        glassBorder = scheme.primary.copy(alpha = if (isLight) 0.35f else 0.45f),
    )
    CompositionLocalProvider(LocalNeon provides neon) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}
