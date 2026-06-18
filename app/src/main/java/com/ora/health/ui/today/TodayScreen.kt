package com.ora.health.ui.today

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import com.ora.health.domain.model.Confidence
import com.ora.health.domain.model.CyclePhase
import com.ora.health.domain.model.PredictionResult
import com.ora.health.ui.settings.ExportEvent
import com.ora.health.ui.theme.ConfHigh
import com.ora.health.ui.theme.ConfLow
import com.ora.health.ui.theme.ConfMedium
import com.ora.health.ui.theme.PhaseFollicular
import com.ora.health.ui.theme.PhaseLuteal
import com.ora.health.ui.theme.PhaseMenstrual
import com.ora.health.ui.theme.PhaseOvulation
import com.ora.health.ui.theme.CoralPrimary
import com.ora.health.ui.theme.CoralSoft
import com.ora.health.ui.theme.Ink
import com.ora.health.ui.theme.InkSoft
import com.ora.health.ui.theme.LavenderSoft
import com.ora.health.ui.theme.OrchidPink
import com.ora.health.ui.theme.PillShape
import com.ora.health.ui.theme.oraButtonGradient
import com.ora.health.ui.theme.phaseColor
import com.ora.health.ui.theme.phaseGradient
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")
private val DAY_FMT = DateTimeFormatter.ofPattern("EEEE, MMMM d")

@Composable
fun TodayScreen(
    onLogClick: () -> Unit,
    onOpenCalendar: () -> Unit = {},
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCorrection by remember { mutableStateOf(false) }

    val phase = state.currentPhase
    val avgLen = (state.prediction as? PredictionResult.Available)?.averageCycleLength ?: 28
    val paused = state.lifeState.pausesCycle

    // Share exported report files
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.exportEvent.collect { event ->
            when (event) {
                is ExportEvent.Ready -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = event.mimeType
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    ContextCompat.startActivity(
                        context, Intent.createChooser(intent, "Share report"), null
                    )
                }
                is ExportEvent.Error -> { /* surfaced silently for now */ }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Hero with soft phase gradient + floating decorative blobs ─────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(phaseGradient(phase))
            ) {
                HeroBlobs(accent = phaseColor(phase), modifier = Modifier.matchParentSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HeroTopBar()
                    Spacer(Modifier.height(8.dp))
                    CycleRing(
                        phase = phase,
                        cycleDay = state.cycleDay,
                        avgCycleLength = avgLen,
                        daysUntilPeriod = daysUntilPeriod(state.prediction),
                        pausedLabel = if (paused) state.lifeState.label else null,
                        onStartFirstPeriod = { showCorrection = true },
                        modifier = Modifier.size(264.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        // ── First-run welcome card (dismissed once user taps it) ─────────────
        if (!state.dashboardWelcomeDismissed) {
            item {
                DashboardWelcomeCard(
                    onDismiss = viewModel::dismissWelcomeCard,
                    onLogPeriod = { showCorrection = true },
                    onLogSymptoms = onLogClick,
                    modifier = cardModifier()
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        if (paused) {
            item {
                LifeStateBanner(
                    emoji = state.lifeState.emoji,
                    text = state.lifeState.banner,
                    onResume = viewModel::resumeCycling,
                    modifier = cardModifier()
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        if (state.isPeriodOngoing && !paused) {
            item { PeriodEndCard(viewModel::logPeriodEnd, cardModifier()) ; Spacer(Modifier.height(12.dp)) }
        }

        // ── The feature hub: every answer one tap away ────────────────────────
        item {
            AnswerHub(
                state = state,
                onOpenCalendar = onOpenCalendar,
                onPeriodStarted = { showCorrection = true },
                onExportCsv = viewModel::exportCsv,
                onExportPdf = viewModel::exportPdf,
                onToggleReminder = viewModel::toggleReminder,
                onLogIntimacy = viewModel::logIntimacyToday,
                onSetExcluded = viewModel::setCycleExcluded,
                onEditLog = onLogClick,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(16.dp))
        }

        item {
            QuickLogRow(viewModel::quickLogSymptom, onLogClick, Modifier.fillMaxWidth().padding(horizontal = 20.dp))
            Spacer(Modifier.height(12.dp))
        }

        // What you've logged today — closes the feedback loop after saving
        state.todayLog?.takeIf { it.hasContent() }?.let { log ->
            item {
                LoggedTodayCard(log, onEdit = onLogClick, modifier = cardModifier())
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showCorrection) {
        CorrectionBottomSheet(
            predictedDate = (state.prediction as? PredictionResult.Available)?.predictedStart,
            onConfirm = { d, r -> viewModel.correctPrediction(d, r) },
            onDismiss = { showCorrection = false }
        )
    }
}

@Composable
private fun cardModifier() = Modifier.fillMaxWidth().padding(horizontal = 20.dp)

// ── Decorative translucent blobs floating in the hero ─────────────────────────

@Composable
private fun HeroBlobs(accent: Color, modifier: Modifier = Modifier) {
    val drift = rememberInfiniteTransition(label = "blobDrift")
    val t by drift.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blobT"
    )
    Canvas(modifier) {
        drawCircle(
            color = accent.copy(alpha = 0.06f),
            radius = size.width * 0.34f,
            center = Offset(size.width * (0.92f - 0.04f * t), size.height * (0.18f + 0.05f * t))
        )
        drawCircle(
            color = accent.copy(alpha = 0.05f),
            radius = size.width * 0.26f,
            center = Offset(size.width * (0.06f + 0.05f * t), size.height * (0.78f - 0.05f * t))
        )
    }
}

// ── Top bar with time-aware greeting ──────────────────────────────────────────

@Composable
private fun HeroTopBar() {
    val hour = LocalTime.now().hour
    val (greeting, emoji) = when {
        hour < 12 -> "Good morning" to "☀️"
        hour < 17 -> "Good afternoon" to "🌤️"
        else -> "Good evening" to "🌙"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("$greeting $emoji", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(LocalDate.now().format(DAY_FMT), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { }) {
            Icon(Icons.Outlined.Lock, contentDescription = "Lock app",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ── The signature cycle ring ──────────────────────────────────────────────────

@Composable
private fun CycleRing(
    phase: CyclePhase,
    cycleDay: Int?,
    avgCycleLength: Int,
    daysUntilPeriod: Int?,
    onStartFirstPeriod: () -> Unit,
    modifier: Modifier = Modifier,
    pausedLabel: String? = null
) {
    val accent = phaseColor(phase)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surface
    // When paused (pregnancy/postpartum/loss/manual) the ring rests and shows no prediction.
    val isEmpty = pausedLabel != null || phase == CyclePhase.UNKNOWN || cycleDay == null

    val animatedDay by animateFloatAsState(
        targetValue = (cycleDay ?: 0).toFloat(),
        animationSpec = tween(900),
        label = "ringDay"
    )

    val breath = rememberInfiniteTransition(label = "breath")
    val breathScale by breath.animateFloat(
        initialValue = 0.985f, targetValue = 1.015f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "breathScale"
    )
    val shimmerAngle by breath.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerAngle"
    )

    Box(
        modifier = modifier.graphicsLayer {
            if (isEmpty) { scaleX = breathScale; scaleY = breathScale }
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 18.dp.toPx()
            val inset = stroke / 2 + 8.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val anglePerDay = 360f / avgCycleLength
            val gap = 3f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = center
            )

            if (isEmpty) {
                drawArc(trackColor.copy(alpha = 0.55f), -90f, 360f, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color.Transparent, accent.copy(alpha = 0.55f), Color.Transparent)
                    ),
                    startAngle = shimmerAngle, sweepAngle = 80f, useCenter = false,
                    topLeft = topLeft, size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                return@Canvas
            }

            val ov = (avgCycleLength - 14).coerceIn(10, 20)
            val segments = listOf(
                Triple(1 to 5, PhaseMenstrual, "m"),
                Triple(6 to (ov - 2), PhaseFollicular, "f"),
                Triple((ov - 1) to (ov + 1), PhaseOvulation, "o"),
                Triple((ov + 2) to avgCycleLength, PhaseLuteal, "l")
            )
            drawArc(trackColor.copy(alpha = 0.5f), -90f, 360f, false, topLeft, arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round))

            segments.forEach { (range, color, _) ->
                val (a, b) = range
                if (b < a) return@forEach
                val start = -90f + (a - 1) * anglePerDay + gap / 2
                val sweep = (b - a + 1) * anglePerDay - gap
                if (sweep > 0) {
                    drawArc(color, start, sweep, false, topLeft, arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round))
                }
            }

            val dayForMarker = animatedDay.coerceIn(1f, avgCycleLength.toFloat())
            val markerAngleDeg = -90f + (dayForMarker - 0.5f) * anglePerDay
            val markerAngleRad = markerAngleDeg * PI.toFloat() / 180f
            val radius = arcSize.width / 2
            val cx = size.width / 2 + radius * cos(markerAngleRad)
            val cy = size.height / 2 + radius * sin(markerAngleRad)
            drawCircle(accent.copy(alpha = 0.30f), radius = stroke * 1.05f, center = Offset(cx, cy))
            drawCircle(surface, radius = stroke * 0.66f, center = Offset(cx, cy))
            drawCircle(accent, radius = stroke * 0.42f, center = Offset(cx, cy))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (!isEmpty) {
                Text("DAY", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
                Text("$cycleDay", style = MaterialTheme.typography.displayLarge,
                    color = accent, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(phaseEmoji(phase), fontSize = 14.sp)
                    Spacer(Modifier.width(5.dp))
                    Text(phase.label, style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground)
                }
                daysUntilPeriod?.let { d ->
                    val txt = when {
                        d > 1 -> "Period in $d days"
                        d == 1 -> "Period likely tomorrow"
                        d == 0 -> "Period likely today"
                        else -> "Period is ${-d} days late"
                    }
                    Text(txt, style = MaterialTheme.typography.bodySmall, color = onSurfaceVariant)
                }
            } else if (pausedLabel != null) {
                Text("🤍", fontSize = 30.sp)
                Spacer(Modifier.height(6.dp))
                Text("Paused", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Text(pausedLabel, style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant, textAlign = TextAlign.Center)
            } else {
                Text("🌸", fontSize = 30.sp)
                Spacer(Modifier.height(6.dp))
                Text("Hi there", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Text("Log your first period to\nwake up your cycle ring",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant,
                    textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onStartFirstPeriod,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Log my period", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

internal fun phaseEmoji(phase: CyclePhase): String = when (phase) {
    CyclePhase.MENSTRUAL -> "🩸"
    CyclePhase.FOLLICULAR -> "🌱"
    CyclePhase.OVULATION -> "🌕"
    CyclePhase.LUTEAL -> "🌙"
    else -> "✨"
}

// ── Cards ──────────────────────────────────────────────────────────────────────

@Composable
private fun PeriodEndCard(onEnd: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PhaseMenstrual.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🩸", fontSize = 22.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Period ongoing", style = MaterialTheme.typography.titleSmall,
                    color = PhaseMenstrual, fontWeight = FontWeight.SemiBold)
                Text("Mark it complete when it ends", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onEnd) {
                Icon(Icons.Outlined.CheckCircle, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp)); Text("Ended")
            }
        }
    }
}

@Composable
private fun LifeStateBanner(
    emoji: String,
    text: String,
    onResume: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 22.sp)
                Spacer(Modifier.width(12.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onResume, modifier = Modifier.align(Alignment.End)) {
                Text("Resume tracking")
            }
        }
    }
}

@Composable
internal fun ConfidenceBar(confidence: Confidence) {
    val (color, label, fraction) = when (confidence) {
        Confidence.HIGH -> Triple(ConfHigh, "High confidence", 1f)
        Confidence.MEDIUM -> Triple(ConfMedium, "Medium confidence", 0.62f)
        Confidence.LOW -> Triple(ConfLow, "Low — wider range", 0.32f)
    }
    val animatedFraction by animateFloatAsState(
        targetValue = fraction, animationSpec = tween(700), label = "confFill"
    )
    Column {
        Box(
            Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.14f))
        ) {
            Box(
                Modifier.fillMaxWidth(animatedFraction).height(8.dp).clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

internal fun confidenceCopy(c: Confidence, v: Int) = when (c) {
    Confidence.HIGH -> "Your cycle is very regular — this estimate is likely within a day."
    Confidence.MEDIUM -> "Your cycles vary by ~$v days, so this is a window, not a single date."
    Confidence.LOW -> "Your cycles vary quite a bit. This wider window reflects that honestly."
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickLogRow(onSymptom: (String) -> Unit, onMore: () -> Unit, modifier: Modifier = Modifier) {
    var logged by remember { mutableStateOf<Set<String>>(emptySet()) }
    val quickItems = listOf(
        "💢" to "Cramps", "🤯" to "Headache", "🎈" to "Bloating",
        "🪫" to "Fatigue", "🎭" to "Mood swings"
    )
    Column(modifier) {
        Text("QUICK LOG", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickItems) { (emoji, s) ->
                val isLogged = s in logged
                FilterChip(
                    selected = isLogged,
                    onClick = {
                        if (!isLogged) { onSymptom(s); logged = logged + s }
                    },
                    label = { Text(if (isLogged) "✓ $s" else "$emoji $s") },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            item {
                FilterChip(
                    selected = false, onClick = onMore, label = { Text("+ More") },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}

// ── Logged-today summary ───────────────────────────────────────────────────────

private fun DailyLog.hasContent(): Boolean =
    flow != FlowIntensity.NONE || symptomSet().isNotEmpty() || moodSet().isNotEmpty() ||
            energyLevel != null || notes != null

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoggedTodayCard(log: DailyLog, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier, shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("✅ LOGGED TODAY", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onEdit) { Text("Edit") }
            }
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (log.flow != FlowIntensity.NONE) {
                    SummaryChip("🩸 ${log.flow.name.lowercase().replaceFirstChar { it.uppercase() }}",
                        PhaseMenstrual)
                }
                log.energyLevel?.let { SummaryChip("🔋 Energy $it/5", PhaseFollicular) }
                log.moodSet().forEach { m ->
                    SummaryChip(m.name.lowercase().replaceFirstChar { it.uppercase() },
                        MaterialTheme.colorScheme.primary)
                }
                log.symptomSet().forEach { s ->
                    SummaryChip(s, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(label: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.12f))
    ) {
        Text(label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

internal fun daysUntilPeriod(prediction: PredictionResult?): Int? {
    val p = prediction as? PredictionResult.Available ?: return null
    return ChronoUnit.DAYS.between(LocalDate.now(), p.predictedStart).toInt()
}

// ── Fertile window (shared with AnswerHub) ─────────────────────────────────────

internal data class FertileWindow(val start: LocalDate, val end: LocalDate, val ovulation: LocalDate)

internal fun fertileWindow(prediction: PredictionResult?): FertileWindow? {
    val p = prediction as? PredictionResult.Available ?: return null
    val ovulation = p.predictedStart.minusDays(14)
    return FertileWindow(ovulation.minusDays(5), ovulation.plusDays(1), ovulation)
}

// ── Daily tips for the current phase (shared with AnswerHub) ───────────────────

internal data class PhaseTip(val emoji: String, val title: String, val body: String)

internal fun tipsFor(phase: CyclePhase): List<PhaseTip> = when (phase) {
    CyclePhase.MENSTRUAL -> listOf(
        PhaseTip("🛌", "Rest counts", "Cramps respond to heat and gentle movement — a walk beats a hard workout today."),
        PhaseTip("🥬", "Refill iron", "Bleeding costs iron. Leafy greens, lentils or red meat help you rebuild."),
        PhaseTip("💧", "Hydrate more", "Extra water can genuinely ease period bloating and headaches.")
    )
    CyclePhase.FOLLICULAR -> listOf(
        PhaseTip("🏃‍♀️", "Push harder", "Rising estrogen boosts stamina — this is your best window for tough workouts."),
        PhaseTip("🧠", "Plan & create", "Focus and creativity tend to peak now. Schedule demanding work this week."),
        PhaseTip("🥗", "Fuel it", "Your body handles carbs especially well right now — feed those workouts.")
    )
    CyclePhase.OVULATION -> listOf(
        PhaseTip("⚡", "Peak energy", "Estrogen is peaking. Energy, mood and confidence usually peak with it."),
        PhaseTip("🗣️", "Say the hard thing", "Communication skills peak around ovulation — a good day for big conversations."),
        PhaseTip("🌡️", "Log your BBT", "Temperature rises ~0.3°C after ovulation. Logging it sharpens predictions.")
    )
    CyclePhase.LUTEAL -> listOf(
        PhaseTip("🍫", "Cravings are real", "Progesterone raises appetite. Protein plus complex carbs steady the dips."),
        PhaseTip("🧘‍♀️", "Lower the bar", "PMS week isn't laziness — your body is working hard. Scale back guilt-free."),
        PhaseTip("😴", "Guard your sleep", "Sleep quality dips in late luteal. Earlier nights genuinely help.")
    )
    CyclePhase.LATE -> listOf(
        PhaseTip("🤍", "Late ≠ wrong", "Stress, travel or illness shift cycles. A few days late is usually nothing."),
        PhaseTip("📝", "Keep logging", "Daily logs help Ora tell a shifted cycle from a skipped one."),
        PhaseTip("🩺", "When to check", "10+ days late or worried? A test or GP visit brings peace of mind.")
    )
    else -> emptyList()
}

// ── First-run dashboard welcome card ─────────────────────────────────────────

@Composable
private fun DashboardWelcomeCard(
    onDismiss: () -> Unit,
    onLogPeriod: () -> Unit,
    onLogSymptoms: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(CoralSoft, LavenderSoft))
                )
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Welcome to Ora 🌸",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = InkSoft, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Here's where to start:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                Spacer(Modifier.height(16.dp))
                val actions = listOf(
                    Triple("📅", "Add your last period date", onLogPeriod),
                    Triple("🩺", "Log today's symptoms", onLogSymptoms)
                )
                actions.forEach { (emoji, label, action) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(PillShape)
                            .background(Color.White.copy(alpha = 0.65f))
                            .clickable(onClick = action)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(emoji, fontSize = 18.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                        Text("→", color = CoralPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(12.dp))
                // Profile completion progress bar
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Profile Completion", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                        Text("35%", style = MaterialTheme.typography.labelMedium, color = CoralPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(PillShape)
                            .background(Color.White.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(0.35f).height(8.dp).clip(PillShape)
                                .background(oraButtonGradient())
                        )
                    }
                }
            }
        }
    }
}
