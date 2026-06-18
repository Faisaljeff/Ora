package com.ora.health.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ora.health.domain.model.CyclePhase

private val LightColors = lightColorScheme(
    primary            = Sage700,
    onPrimary          = Color.White,
    primaryContainer   = Sage100,
    onPrimaryContainer = Sage700,
    secondary          = Rose300,
    onSecondary        = Color.White,
    tertiary           = Clay500,
    onTertiary         = Color.White,
    tertiaryContainer  = Clay100,
    background         = Sand50,
    onBackground       = Ink,
    surface            = Surface,
    onSurface          = Ink,
    surfaceVariant     = Sand100,
    onSurfaceVariant   = InkSoft,
    outline            = Sand200,
    outlineVariant     = Sand200
)

private val DarkColors = darkColorScheme(
    primary            = SageDark,
    onPrimary          = DarkBg,
    primaryContainer   = Sage700,
    onPrimaryContainer = Sage100,
    secondary          = Rose300,
    onSecondary        = DarkBg,
    tertiary           = Clay500,
    onTertiary         = DarkBg,
    tertiaryContainer  = Color(0xFF4A2E55),
    background         = DarkBg,
    onBackground       = DarkInk,
    surface            = DarkSurface,
    onSurface          = DarkInk,
    surfaceVariant     = DarkSurface2,
    onSurfaceVariant   = DarkInkSoft,
    outline            = Color(0xFF45403A),
    outlineVariant     = Color(0xFF3A352F)
)

/** Generous, soft corner radii throughout — calmer than sharp Material defaults. */
val OraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Full pill shape for the large CTA buttons used throughout onboarding. */
val PillShape = RoundedCornerShape(50)

@Composable
fun OraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = OraTypography,
        shapes = OraShapes,
        content = content
    )
}

// ── Phase visuals ──────────────────────────────────────────────────────────────

fun phaseColor(phase: CyclePhase): Color = when (phase) {
    CyclePhase.MENSTRUAL -> PhaseMenstrual
    CyclePhase.FOLLICULAR -> PhaseFollicular
    CyclePhase.OVULATION -> PhaseOvulation
    CyclePhase.LUTEAL -> PhaseLuteal
    CyclePhase.LATE, CyclePhase.UNKNOWN -> PhaseLate
}

/** Soft two-stop vertical gradient used behind the Today hero. */
fun phaseGradient(phase: CyclePhase): Brush {
    val base = phaseColor(phase)
    return Brush.verticalGradient(
        colors = listOf(base.copy(alpha = 0.16f), base.copy(alpha = 0.02f))
    )
}

// ── Brand gradients (onboarding) ────────────────────────────────────────────

/** Full-bleed coral → orchid → lavender hero gradient for onboarding heroes. */
fun oraBrandGradient(): Brush = Brush.verticalGradient(
    colors = listOf(CoralPrimary, OrchidPink, Lavender)
)

/** Soft, low-alpha version for full-screen onboarding backgrounds. */
fun oraSoftBrandGradient(): Brush = Brush.verticalGradient(
    colors = listOf(CoralSoft, LavenderSoft, Sand50)
)

/** Pill-button gradient — coral to orchid, used on every primary onboarding CTA. */
fun oraButtonGradient(): Brush = Brush.horizontalGradient(
    colors = listOf(CoralPrimary, OrchidPink)
)
