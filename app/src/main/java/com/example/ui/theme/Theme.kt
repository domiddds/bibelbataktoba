package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

data class SanctuaryExtraColors(
    val liturgical: LiturgicalPalette = LiturgicalWhite,
    val border: Color = SanctuaryBorder,
    val footerBg: Color = SanctuaryFooterBg,
    val isDark: Boolean = true,
    val activeAccent: Color = LiturgicalWhite.accentOnDark,
    val onActiveAccent: Color = LiturgicalWhite.onAccentOnDark
)

val LocalSanctuaryColors = staticCompositionLocalOf { SanctuaryExtraColors() }

@Composable
fun BibelKatolikTheme(
    darkTheme: Boolean = true,
    liturgicalPalette: LiturgicalPalette = LiturgicalWhite,
    content: @Composable () -> Unit
) {
    val targetAccent = if (darkTheme) liturgicalPalette.accentOnDark else liturgicalPalette.accentOnLight
    val targetOnAccent = if (darkTheme) liturgicalPalette.onAccentOnDark else liturgicalPalette.onAccentOnLight
    val animatedAccent = animateColorAsState(targetAccent, tween(380), label = "accent")
    val animatedHeroFill = animateColorAsState(liturgicalPalette.heroFill, tween(380), label = "heroFill")
    val animatedBg = animateColorAsState(if (darkTheme) SanctuaryBg else ParchmentBg, tween(300), label = "bg")
    val animatedSurface = animateColorAsState(if (darkTheme) SanctuarySurface else ParchmentSurface, tween(300), label = "surface")

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = animatedAccent.value,
            onPrimary = targetOnAccent,
            primaryContainer = animatedHeroFill.value,
            onPrimaryContainer = liturgicalPalette.heroInk,
            secondary = liturgicalPalette.accentOnDark.copy(alpha = 0.85f),
            onSecondary = targetOnAccent,
            background = animatedBg.value,
            onBackground = SanctuaryOnBg,
            surface = animatedSurface.value,
            onSurface = SanctuaryOnBg,
            surfaceVariant = SanctuarySurfaceElevated,
            onSurfaceVariant = SanctuaryOnBgMuted,
            outline = SanctuaryBorder,
            outlineVariant = SanctuaryBorder.copy(alpha = 0.6f)
        )
    } else {
        lightColorScheme(
            primary = animatedAccent.value,
            onPrimary = targetOnAccent,
            primaryContainer = animatedHeroFill.value,
            onPrimaryContainer = liturgicalPalette.heroInk,
            secondary = liturgicalPalette.accentOnLight.copy(alpha = 0.85f),
            onSecondary = Color.White,
            background = animatedBg.value,
            onBackground = ParchmentOnBg,
            surface = animatedSurface.value,
            onSurface = ParchmentOnBg,
            surfaceVariant = ParchmentSurfaceElevated,
            onSurfaceVariant = ParchmentOnBgMuted,
            outline = ParchmentBorder,
            outlineVariant = ParchmentBorder.copy(alpha = 0.65f)
        )
    }

    val extra = SanctuaryExtraColors(
        liturgical = liturgicalPalette.copy(heroFill = animatedHeroFill.value),
        border = if (darkTheme) SanctuaryBorder else ParchmentBorder,
        footerBg = if (darkTheme) SanctuaryFooterBg else ParchmentFooterBg,
        isDark = darkTheme,
        activeAccent = animatedAccent.value,
        onActiveAccent = targetOnAccent
    )

    CompositionLocalProvider(LocalSanctuaryColors provides extra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
