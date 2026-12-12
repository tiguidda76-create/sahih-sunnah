package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ReadingTheme(val key: String) {
    PARCHMENT("parchment"),
    SEPIA("sepia"),
    EMERALD_NIGHT("emerald_night");

    companion object {
        fun fromKey(key: String?): ReadingTheme =
            entries.firstOrNull { it.key == key } ?: PARCHMENT
    }
}

@Immutable
data class KunuzExtendedColors(
    val goldAccent: Color,
    val goldContainer: Color,
    val cardSurface: Color,
    val subtleDivider: Color,
    val arabicInk: Color,
    val isDark: Boolean
)

val LocalKunuzColors = staticCompositionLocalOf {
    KunuzExtendedColors(
        goldAccent = BurnishedGold,
        goldContainer = BurnishedGoldSoft,
        cardSurface = ParchmentCard,
        subtleDivider = ParchmentOutline,
        arabicInk = ParchmentInk,
        isDark = false
    )
}

private val ParchmentColorScheme = lightColorScheme(
    primary = AndalusianEmerald,
    onPrimary = Color.White,
    primaryContainer = AndalusianEmeraldSoft,
    onPrimaryContainer = AndalusianEmeraldDark,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = BurnishedGoldSoft,
    onSecondaryContainer = Color(0xFF4A330B),
    tertiary = TerracottaAccent,
    onTertiary = Color.White,
    background = ParchmentBackground,
    onBackground = ParchmentInk,
    surface = ParchmentBackground,
    onSurface = ParchmentInk,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = ParchmentInkMuted,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutline.copy(alpha = 0.6f)
)

private val SepiaColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = SepiaCard,
    primaryContainer = SepiaPrimarySoft,
    onPrimaryContainer = SepiaInk,
    secondary = SepiaGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAD7B0),
    onSecondaryContainer = Color(0xFF472F0B),
    tertiary = AndalusianEmerald,
    onTertiary = Color.White,
    background = SepiaBackground,
    onBackground = SepiaInk,
    surface = SepiaBackground,
    onSurface = SepiaInk,
    surfaceVariant = SepiaSurface,
    onSurfaceVariant = SepiaInkMuted,
    surfaceContainerLowest = SepiaCard,
    surfaceContainerLow = SepiaSurface,
    surfaceContainer = SepiaSurface,
    surfaceContainerHigh = SepiaSurfaceHigh,
    outline = SepiaOutline,
    outlineVariant = SepiaOutline.copy(alpha = 0.6f)
)

private val EmeraldNightColorScheme = darkColorScheme(
    primary = NightEmerald,
    onPrimary = Color(0xFF052119),
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = Color(0xFFD1F2E4),
    secondary = NightGold,
    onSecondary = Color(0xFF2E2005),
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = Color(0xFFF6DFAB),
    tertiary = Color(0xFFE08E79),
    onTertiary = Color(0xFF33140D),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightBackground,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightCard,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutline.copy(alpha = 0.65f)
)

private val KunuzShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KunuzSunnahTheme(
    readingTheme: ReadingTheme = ReadingTheme.PARCHMENT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (readingTheme) {
        ReadingTheme.PARCHMENT -> ParchmentColorScheme
        ReadingTheme.SEPIA -> SepiaColorScheme
        ReadingTheme.EMERALD_NIGHT -> EmeraldNightColorScheme
    }

    val extendedColors = when (readingTheme) {
        ReadingTheme.PARCHMENT -> KunuzExtendedColors(
            goldAccent = BurnishedGold,
            goldContainer = BurnishedGoldSoft,
            cardSurface = ParchmentCard,
            subtleDivider = ParchmentOutline,
            arabicInk = Color(0xFF14211C),
            isDark = false
        )
        ReadingTheme.SEPIA -> KunuzExtendedColors(
            goldAccent = SepiaGold,
            goldContainer = Color(0xFFEAD7B0),
            cardSurface = SepiaCard,
            subtleDivider = SepiaOutline,
            arabicInk = Color(0xFF281B0F),
            isDark = false
        )
        ReadingTheme.EMERALD_NIGHT -> KunuzExtendedColors(
            goldAccent = NightGold,
            goldContainer = NightGoldContainer,
            cardSurface = NightCard,
            subtleDivider = NightOutline,
            arabicInk = Color(0xFFF8F3E8),
            isDark = true
        )
    }

    CompositionLocalProvider(LocalKunuzColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KunuzTypography,
            shapes = KunuzShapes,
            content = content
        )
    }
}
