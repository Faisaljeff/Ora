package com.ora.health.ui.onboarding.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ora.health.ui.theme.CoralPrimary
import com.ora.health.ui.theme.CoralSoft
import com.ora.health.ui.theme.Lavender
import com.ora.health.ui.theme.LavenderSoft
import com.ora.health.ui.theme.Mint
import com.ora.health.ui.theme.OrchidPink
import com.ora.health.ui.theme.Peach
import com.ora.health.ui.theme.PillShape
import com.ora.health.ui.theme.oraButtonGradient
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// ── Gentle floating motion ─────────────────────────────────────────────────

@Composable
private fun rememberFloatOffset(periodMs: Int): Float {
    val transition = rememberInfiniteTransition(label = "float")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Reverse),
        label = "floatT"
    )
    return t
}

/** Wraps content with a gentle vertical bob — the "gentle floating motion" from the brand brief. */
@Composable
fun GentleFloat(
    modifier: Modifier = Modifier,
    amplitude: Dp = 6.dp,
    periodMs: Int = 2400,
    content: @Composable () -> Unit
) {
    val t = rememberFloatOffset(periodMs)
    Box(modifier = modifier.graphicsLayer { translationY = (t - 0.5f) * 2f * amplitude.toPx() }) {
        content()
    }
}

// ── Floating petals (decorative background layer) ──────────────────────────

private data class Petal(val x: Float, val sizeFrac: Float, val speed: Float, val phase: Float, val angle: Float, val color: Color)

/**
 * Soft, low-alpha petals drifting upward in a loop. Pure Canvas + InfiniteTransition —
 * no Lottie dependency. Intended as a background layer behind hero content.
 */
@Composable
fun FloatingPetals(
    modifier: Modifier = Modifier,
    count: Int = 10,
    seed: Int = 7
) {
    val palette = listOf(CoralPrimary, OrchidPink, Lavender, Peach, Mint)
    val petals = remember(seed, count) {
        val rnd = Random(seed)
        List(count) {
            Petal(
                x = rnd.nextFloat(),
                sizeFrac = 0.035f + rnd.nextFloat() * 0.045f,
                speed = 0.06f + rnd.nextFloat() * 0.08f,
                phase = rnd.nextFloat(),
                angle = rnd.nextFloat() * 360f,
                color = palette[it % palette.size]
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "petals")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(22_000, easing = LinearEasing)),
        label = "petalsT"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        petals.forEach { petal ->
            val travel = (t * petal.speed * 10f + petal.phase) % 1f
            val y = h * (1f - travel) - h * 0.1f
            val sway = sin((t * 2 * PI * 2 + petal.phase * 2 * PI)).toFloat() * w * 0.03f
            val cx = petal.x * w + sway
            val petalW = w * petal.sizeFrac
            val petalH = petalW * 1.7f
            val alpha = 0.10f + 0.10f * sin((travel * PI)).toFloat().coerceIn(0f, 1f)
            rotate(degrees = petal.angle, pivot = Offset(cx, y)) {
                drawOval(
                    color = petal.color.copy(alpha = alpha),
                    topLeft = Offset(cx - petalW / 2, y - petalH / 2),
                    size = Size(petalW, petalH)
                )
            }
        }
    }
}

// ── Blooming flower ──────────────────────────────────────────────────────────

/**
 * Six-petal flower that blooms from [progress] 0 (closed bud) to 1 (full bloom).
 * Caller drives [progress] via animateFloatAsState for an entrance animation.
 */
@Composable
fun BloomingFlower(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val petalColors = listOf(CoralPrimary, OrchidPink, Lavender)
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val center = Offset(size.width / 2, size.height / 2)
        val petalLen = s * 0.42f * progress
        val petalWidth = s * 0.20f * (0.4f + 0.6f * progress)
        for (i in 0 until 6) {
            val angle = i * 60f
            rotate(degrees = angle, pivot = center) {
                drawOval(
                    color = petalColors[i % petalColors.size].copy(alpha = 0.85f),
                    topLeft = Offset(center.x - petalWidth / 2, center.y - petalLen),
                    size = Size(petalWidth, petalLen)
                )
            }
        }
        drawCircle(color = Peach, radius = s * 0.10f * progress, center = center)
    }
}

// ── Moon phase row (decorative motif) ───────────────────────────────────────

@Composable
fun MoonPhaseRow(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "moon")
    val pulse by transition.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "moonPulse"
    )
    val fractions = listOf(0.15f, 0.4f, 0.65f, 0.9f, 1f)
    Row(modifier = modifier) {
        fractions.forEachIndexed { i, frac ->
            Canvas(modifier = Modifier.size(20.dp).padding(horizontal = 3.dp)) {
                val r = size.minDimension / 2
                val center = Offset(size.width / 2, size.height / 2)
                drawCircle(Lavender.copy(alpha = 0.18f), radius = r, center = center)
                val alpha = if (i == fractions.lastIndex) pulse else 0.9f
                drawCircle(OrchidPink.copy(alpha = alpha), radius = r * frac, center = center)
            }
        }
    }
}

// ── Progress bar ─────────────────────────────────────────────────────────────

@Composable
fun OraProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = LavenderSoft,
    height: Dp = 8.dp
) {
    val animated by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(PillShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(fraction = animated.coerceIn(0.02f, 1f))
                .clip(PillShape)
                .background(oraButtonGradient())
        )
    }
}

// ── Buttons ───────────────────────────────────────────────────────────────────

@Composable
fun OraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(PillShape)
            .background(if (enabled) oraButtonGradient() else Brush.horizontalGradient(listOf(CoralSoft, CoralSoft)))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(PillShape)
            .border(1.5.dp, MaterialTheme.colorScheme.outline, PillShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    }
}

// ── Selectable card ───────────────────────────────────────────────────────────

@Composable
fun OraSelectableCard(
    title: String,
    subtitle: String? = null,
    emoji: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    multiSelect: Boolean = false,
    modifier: Modifier = Modifier
) {
    val role = if (multiSelect) Role.Checkbox else Role.RadioButton
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(if (selected) 6.dp else 2.dp, MaterialTheme.shapes.large, ambientColor = OrchidPink.copy(alpha = 0.3f))
            .clip(MaterialTheme.shapes.large)
            .background(
                if (selected) Brush.horizontalGradient(listOf(CoralSoft, LavenderSoft))
                else Brush.horizontalGradient(listOf(Color.White, Color.White))
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) OrchidPink else MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.large
            )
            .toggleable(value = selected, role = role, onValueChange = { onClick() })
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (emoji != null) {
                Text(emoji, style = MaterialTheme.typography.headlineSmall)
                Box(modifier = Modifier.size(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
