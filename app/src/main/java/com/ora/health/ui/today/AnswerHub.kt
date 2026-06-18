package com.ora.health.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ora.health.domain.model.CyclePhase
import com.ora.health.domain.model.PredictionResult
import com.ora.health.domain.model.UserGoal
import com.ora.health.ui.theme.ConfHigh
import com.ora.health.ui.theme.ConfMedium
import com.ora.health.ui.theme.PhaseFollicular
import com.ora.health.ui.theme.PhaseLuteal
import com.ora.health.ui.theme.PhaseMenstrual
import com.ora.health.ui.theme.PhaseOvulation
import com.ora.health.ui.theme.Rose300
import com.ora.health.ui.theme.phaseColor
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// ── Which question a tile answers ──────────────────────────────────────────────

private enum class HubAnswer { HEALTH_SCORE, OVULATION, NEXT_PERIOD, PHASE, PATTERN, HISTORY, INTIMACY, REPORT, REMINDERS, PRIVACY }

private data class HubTile(
    val answer: HubAnswer,
    val emoji: String,
    val title: String,
    val headline: String,
    val tint: Color
)

// ── The hub: a live tile grid + an answer sheet per tile ───────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnswerHub(
    state: TodayUiState,
    onOpenCalendar: () -> Unit,
    onPeriodStarted: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onLogIntimacy: () -> Unit,
    onSetExcluded: (Long, Boolean, String?) -> Unit,
    onEditLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf<HubAnswer?>(null) }
    val tiles = buildTiles(state)

    Column(modifier) {
        Text("GET ANSWERS — tap any card", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 2
        ) {
            tiles.forEach { tile ->
                AnswerTileCard(tile, Modifier.weight(1f)) { active = tile.answer }
            }
        }
    }

    if (active != null) {
        ModalBottomSheet(
            onDismissRequest = { active = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                when (active) {
                    HubAnswer.HEALTH_SCORE -> HealthScoreSheet(state)
                    HubAnswer.OVULATION -> OvulationSheet(state) { active = null; onOpenCalendar() }
                    HubAnswer.NEXT_PERIOD -> NextPeriodSheet(state) { active = null; onPeriodStarted() }
                    HubAnswer.PHASE -> PhaseSheet(state)
                    HubAnswer.PATTERN -> PatternSheet(state)
                    HubAnswer.HISTORY -> HistorySheet(state, onSetExcluded)
                    HubAnswer.INTIMACY -> IntimacySheet(state, onLogIntimacy)
                    HubAnswer.REPORT -> ReportSheet(
                        onCsv = { active = null; onExportCsv() },
                        onPdf = { active = null; onExportPdf() }
                    )
                    HubAnswer.REMINDERS -> RemindersSheet(state, onToggleReminder)
                    HubAnswer.PRIVACY -> PrivacySheet(state)
                    null -> {}
                }
            }
        }
    }
}

// ── Tile catalog, ordered by the user's goal ───────────────────────────────────

private fun buildTiles(state: TodayUiState): List<HubTile> {
    val today = LocalDate.now()
    val p = state.prediction as? PredictionResult.Available

    val ovulation = HubTile(
        HubAnswer.OVULATION, "🌼", "Ovulation",
        headline = fertileWindow(state.prediction)?.let { fw ->
            val d = ChronoUnit.DAYS.between(today, fw.ovulation).toInt()
            val rel = when { d > 1 -> "in $d days"; d == 1 -> "tomorrow"; d == 0 -> "today"; else -> "${-d}d ago" }
            "${fw.ovulation.format(DATE_FMT)} · $rel"
        } ?: "Log 1 more cycle",
        tint = PhaseOvulation
    )
    val nextPeriod = HubTile(
        HubAnswer.NEXT_PERIOD, "🩸", "Next period",
        headline = p?.let {
            if (it.rangeStart == it.rangeEnd) it.rangeStart.format(DATE_FMT)
            else "${it.rangeStart.format(DATE_FMT)} – ${it.rangeEnd.format(DATE_FMT)}"
        } ?: "Need 1 more cycle",
        tint = PhaseMenstrual
    )
    val phaseTile = HubTile(
        HubAnswer.PHASE, phaseEmoji(state.currentPhase), "Today's phase",
        headline = if (state.currentPhase != CyclePhase.UNKNOWN && state.cycleDay != null)
            "${state.currentPhase.label} · Day ${state.cycleDay}" else "Log your period",
        tint = phaseColor(state.currentPhase)
    )
    val pattern = HubTile(
        HubAnswer.PATTERN, "📊", "Cycle pattern",
        headline = p?.let { "avg ${it.averageCycleLength}d · ±${it.cycleVariability}d" }
            ?: "Not enough data",
        tint = PhaseFollicular
    )
    val report = HubTile(
        HubAnswer.REPORT, "🧾", "Doctor report",
        headline = "PDF / CSV ready", tint = PhaseFollicular
    )
    val reminders = HubTile(
        HubAnswer.REMINDERS, "🔔", "Reminders",
        headline = if (state.reminderEnabled) "On · ${state.reminderTime}" else "Off",
        tint = PhaseOvulation
    )
    val history = HubTile(
        HubAnswer.HISTORY, "📜", "Period history",
        headline = state.cycleHistory.firstOrNull()?.let { "Last: ${it.startDate.format(DATE_FMT)}" }
            ?: "None logged yet",
        tint = PhaseLuteal
    )
    val lastStart = state.cycleHistory.firstOrNull()?.startDate
    val thisCycle = if (lastStart != null)
        state.intimacyDates.filter { !it.isBefore(lastStart) } else emptyList()
    val fertileCount = thisCycle.count {
        inFertileWindow(it, state.cycleHistory.map { c -> c.startDate }, p?.predictedStart) == true
    }
    val intimacy = HubTile(
        HubAnswer.INTIMACY, "🤍", "Intimacy",
        headline = when {
            thisCycle.isEmpty() -> "Tap to track"
            state.birthControlMode -> "${thisCycle.size} this cycle"
            fertileCount > 0 -> "${thisCycle.size} this cycle · $fertileCount 🌼"
            else -> "${thisCycle.size} this cycle"
        },
        tint = Rose300
    )
    val privacy = HubTile(
        HubAnswer.PRIVACY, "🔒", "Privacy",
        headline = if (state.syncEnabled) "Encrypted backup on" else "100% on this phone",
        tint = PhaseLuteal
    )
    val health = HubTile(
        HubAnswer.HEALTH_SCORE, "💯", "Cycle health",
        headline = state.healthScore?.let {
            if (it.hasEnoughData) "${it.total}/100 · ${it.headline}" else "Keep logging"
        } ?: "Keep logging",
        tint = PhaseFollicular
    )

    // When life is paused (pregnancy/postpartum/loss/manual), hide everything prediction-based.
    if (state.lifeState.pausesCycle) {
        return listOf(history, pattern, report, reminders, privacy, intimacy)
    }

    // Teen mode: education-first, no fertility/intimacy surfaces.
    if (state.teenMode) {
        return listOf(health, nextPeriod, phaseTile, pattern, history, report, reminders, privacy)
    }

    // On hormonal birth control, fertile-window/ovulation surfaces don't apply — drop them.
    if (state.birthControlMode) {
        return listOf(health, nextPeriod, phaseTile, pattern, history, report, reminders, privacy)
    }

    // Goal-aware ordering — the most relevant question sits top-left
    return when (state.goal) {
        UserGoal.TTC, UserGoal.AVOID_PREGNANCY ->
            listOf(ovulation, intimacy, nextPeriod, phaseTile, health, pattern, history, report)
        UserGoal.REPRODUCTIVE_HEALTH ->
            listOf(health, pattern, nextPeriod, phaseTile, history, ovulation, intimacy, report)
        else ->
            listOf(health, nextPeriod, phaseTile, ovulation, pattern, history, privacy, report)
    }
}

/**
 * Whether a date fell inside the fertile window of its own cycle.
 * Retrospective cycles are exact (we know when the next period actually came);
 * the current cycle uses the predicted next start. Null = can't tell yet.
 */
private fun inFertileWindow(
    date: java.time.LocalDate,
    cycleStarts: List<java.time.LocalDate>,
    predictedNext: java.time.LocalDate?
): Boolean? {
    val nextStart = cycleStarts.sorted().firstOrNull { it.isAfter(date) } ?: predictedNext ?: return null
    val ovulation = nextStart.minusDays(14)
    return !date.isBefore(ovulation.minusDays(5)) && !date.isAfter(ovulation.plusDays(1))
}

@Composable
private fun AnswerTileCard(tile: HubTile, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = tile.tint.copy(alpha = 0.08f),
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(tile.emoji, fontSize = 22.sp)
            Spacer(Modifier.weight(1f))
            Text(tile.title, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(tile.headline, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = tile.tint, maxLines = 2)
        }
    }
}

// ── Shared sheet building blocks ───────────────────────────────────────────────

@Composable
private fun SheetHeader(emoji: String, eyebrow: String, big: String, bigColor: Color, sub: String? = null) {
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.width(8.dp))
        Text(eyebrow, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(10.dp))
    Text(big, style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold, color = bigColor)
    if (sub != null) {
        Text(sub, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun WhyText(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InsufficientBlock(emoji: String, eyebrow: String, message: String) {
    SheetHeader(emoji, eyebrow, "Not enough data yet", MaterialTheme.colorScheme.onSurface)
    WhyText(message)
    Spacer(Modifier.height(8.dp))
}

// ── Ovulation ──────────────────────────────────────────────────────────────────

@Composable
private fun OvulationSheet(state: TodayUiState, onCalendar: () -> Unit) {
    val fw = fertileWindow(state.prediction)
    if (fw == null) {
        InsufficientBlock("🌼", "OVULATION",
            "Log one more period and Ora will estimate your ovulation day and fertile window here.")
        return
    }
    val today = LocalDate.now()
    val d = ChronoUnit.DAYS.between(today, fw.ovulation).toInt()
    val rel = when {
        d > 1 -> "in $d days"; d == 1 -> "tomorrow"
        d == 0 -> "today — peak fertility"; else -> "${-d} days ago"
    }
    val inWindow = !today.isBefore(fw.start) && !today.isAfter(fw.end)

    SheetHeader("🌼", "OVULATION LIKELY", fw.ovulation.format(DATE_FMT), PhaseOvulation, sub = rel)

    Surface(shape = RoundedCornerShape(14.dp),
        color = PhaseOvulation.copy(alpha = 0.10f), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text("🌸 Fertile window", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${fw.start.format(DATE_FMT)} – ${fw.end.format(DATE_FMT)}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (inWindow) {
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.goal == UserGoal.TTC) "✨ Today is a high-fertility day"
                    else "⚠️ High-fertility day today",
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    WhyText("Ovulation usually happens about 14 days before your next period. The fertile window covers the 5 days before plus the day of ovulation, when conception is possible.")
    if (state.goal == UserGoal.AVOID_PREGNANCY) {
        Spacer(Modifier.height(8.dp))
        Text("Honest note: cycle predictions aren't contraception-grade. Don't rely on this window alone to avoid pregnancy.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    Spacer(Modifier.height(16.dp))
    PrimaryAction("See fertile days on calendar →", onCalendar)
    Spacer(Modifier.height(8.dp))
    Text("💡 Logging BBT and LH tests during this window sharpens the estimate.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Next period ────────────────────────────────────────────────────────────────

@Composable
private fun NextPeriodSheet(state: TodayUiState, onPeriodStarted: () -> Unit) {
    val p = state.prediction as? PredictionResult.Available
    if (p == null) {
        InsufficientBlock("🩸", "NEXT PERIOD",
            "Ora needs at least two logged periods to predict your next one. Log this period and you're almost there.")
        Spacer(Modifier.height(8.dp))
        PrimaryAction("My period started →", onPeriodStarted)
        return
    }
    val range = if (p.rangeStart == p.rangeEnd) p.rangeStart.format(DATE_FMT)
    else "${p.rangeStart.format(DATE_FMT)} – ${p.rangeEnd.format(DATE_FMT)}"

    SheetHeader("🩸", "NEXT PERIOD", range, MaterialTheme.colorScheme.primary,
        sub = "Based on ${p.basedOnCycles} cycle${if (p.basedOnCycles > 1) "s" else ""}")
    ConfidenceBar(p.confidence)
    Spacer(Modifier.height(10.dp))
    WhyText(confidenceCopy(p.confidence, p.cycleVariability) +
            " Ora shows a range, not a single date, because stress, illness or travel can all shift timing — that's normal.")
    Spacer(Modifier.height(16.dp))
    PrimaryAction("My period started →", onPeriodStarted)
}

// ── Phase ──────────────────────────────────────────────────────────────────────

@Composable
private fun PhaseSheet(state: TodayUiState) {
    val phase = state.currentPhase
    if (phase == CyclePhase.UNKNOWN) {
        InsufficientBlock(phaseEmoji(phase), "CURRENT PHASE",
            "Log your first period and Ora will map your menstrual, follicular, ovulation and luteal phases here.")
        return
    }
    SheetHeader(phaseEmoji(phase), "CURRENT PHASE", phase.label, phaseColor(phase),
        sub = state.cycleDay?.let { "Day $it of your cycle" })
    WhyText(phase.description)
    Spacer(Modifier.height(16.dp))
    Text("FOR THIS PHASE", style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    tipsFor(phase).forEach { tip ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Text(tip.emoji, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(tip.title, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold)
                Text(tip.body, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Cycle pattern ──────────────────────────────────────────────────────────────

@Composable
private fun PatternSheet(state: TodayUiState) {
    val lengths = state.recentCycleLengths
    val p = state.prediction as? PredictionResult.Available
    if (lengths.size < 2 || p == null) {
        InsufficientBlock("📊", "CYCLE PATTERN",
            "Once you've logged a few periods, Ora charts your cycle lengths and tells you how regular they are.")
        return
    }
    SheetHeader("📊", "CYCLE PATTERN", "Average ${p.averageCycleLength} days",
        MaterialTheme.colorScheme.primary, sub = "Varies by ±${p.cycleVariability} days")

    // Mini bar chart of recent cycle lengths
    val maxLen = (lengths.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        lengths.forEach { len ->
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text("$len", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                val frac = (len.toFloat() / maxLen).coerceIn(0.12f, 1f)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((90 * frac).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(PhaseFollicular)
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    val verdict = when (p.confidence) {
        com.ora.health.domain.model.Confidence.HIGH ->
            "Your cycles are very regular. Predictions for you are reliable."
        com.ora.health.domain.model.Confidence.MEDIUM ->
            "Your cycles vary a little — completely normal. Ora widens its predictions to match."
        com.ora.health.domain.model.Confidence.LOW ->
            "Your cycles are irregular. That can be natural, or linked to PCOS, stress or perimenopause — worth a chat with a doctor if it's new."
    }
    WhyText(verdict)
}

// ── Doctor report ──────────────────────────────────────────────────────────────

@Composable
private fun ReportSheet(onCsv: () -> Unit, onPdf: () -> Unit) {
    SheetHeader("🧾", "DOCTOR REPORT", "Share your history", MaterialTheme.colorScheme.primary)
    WhyText("Includes a cycle summary plus your daily log — flow, symptoms, moods, pain, and any condition tracking you've enabled. Handy for a GP, gynae or fertility appointment.")
    Spacer(Modifier.height(16.dp))
    PrimaryAction("Export PDF report", onPdf)
    Spacer(Modifier.height(10.dp))
    OutlinedButton(onClick = onCsv, modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp)) {
        Text("Export CSV (spreadsheet)")
    }
    Spacer(Modifier.height(10.dp))
    Text("🔒 Generated on your phone. Nothing is uploaded — you choose where it goes.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Period history ─────────────────────────────────────────────────────────────

@Composable
private fun HistorySheet(state: TodayUiState, onSetExcluded: (Long, Boolean, String?) -> Unit) {
    val entries = state.cycleHistory   // newest first
    if (entries.isEmpty()) {
        InsufficientBlock("📜", "PERIOD HISTORY",
            "Each period you log builds your history here — dates, period length, and cycle length, ready to show a doctor.")
        return
    }
    val p = state.prediction as? PredictionResult.Available
    SheetHeader("📜", "PERIOD HISTORY",
        "${entries.size} period${if (entries.size > 1) "s" else ""} logged",
        MaterialTheme.colorScheme.primary,
        sub = p?.let { "Average cycle ${it.averageCycleLength} days · varies ±${it.cycleVariability}" })

    entries.forEachIndexed { i, entry ->
        val periodLen = entry.endDate?.let {
            ChronoUnit.DAYS.between(entry.startDate, it).toInt() + 1
        }
        // Cycle length = gap to the NEXT chronological start (which is the previous list item)
        val cycleLen = if (i > 0)
            ChronoUnit.DAYS.between(entry.startDate, entries[i - 1].startDate).toInt()
        else null
        val excluded = entry.excludedFromPredictions
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = when {
                excluded -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                i == 0 -> PhaseMenstrual.copy(alpha = 0.08f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🩸", fontSize = 16.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.startDate.format(DATE_FMT) +
                                    (entry.endDate?.let { " – ${it.format(DATE_FMT)}" } ?: " (ongoing)"),
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
                        )
                        periodLen?.let {
                            Text("$it-day period", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        when {
                            excluded -> "excluded"
                            cycleLen != null -> "${cycleLen}d cycle"
                            else -> "current"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (cycleLen != null && !excluded) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                // Let the user exclude an unusual cycle so it doesn't skew predictions.
                Text(
                    if (excluded) "↩︎ Include in predictions"
                    else "Exclude this cycle (sick / travel / stress)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onSetExcluded(entry.id, !excluded, if (!excluded) "Unusual cycle" else null)
                        }
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("🔒 Your full history is included in the Doctor report export. Excluded cycles are kept but skipped when predicting.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Intimacy tracker ───────────────────────────────────────────────────────────

@Composable
private fun IntimacySheet(state: TodayUiState, onLogIntimacy: () -> Unit) {
    val starts = state.cycleHistory.map { it.startDate }
    val predicted = (state.prediction as? PredictionResult.Available)?.predictedStart
    val lastStart = starts.maxOrNull()
    val thisCycle = if (lastStart != null)
        state.intimacyDates.filter { !it.isBefore(lastStart) } else emptyList()
    val fertileThisCycle = thisCycle.count { inFertileWindow(it, starts, predicted) == true }
    val today = LocalDate.now()
    val loggedToday = today in state.intimacyDates

    SheetHeader("🤍", "INTIMACY THIS CYCLE",
        if (thisCycle.isEmpty()) "Nothing logged yet"
        else "${thisCycle.size} time${if (thisCycle.size > 1) "s" else ""}",
        Rose300,
        sub = if (thisCycle.isNotEmpty() && !state.birthControlMode)
            "$fertileThisCycle during your fertile window 🌼" else null)

    if (state.intimacyDates.isNotEmpty()) {
        Text("RECENT", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        state.intimacyDates.take(10).forEach { date ->
            // Fertile-window framing is meaningless on hormonal birth control — suppress it.
            val fertile = if (state.birthControlMode) null else inFertileWindow(date, starts, predicted)
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("🤍", fontSize = 14.sp)
                Spacer(Modifier.width(10.dp))
                Text(date.format(DATE_FMT), style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f))
                when (fertile) {
                    true -> Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(PhaseOvulation.copy(alpha = 0.14f))
                    ) {
                        Text("🌼 fertile window",
                            Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall, color = PhaseOvulation)
                    }
                    false -> Text("outside window", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    null -> {}
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    when {
        state.birthControlMode ->
            WhyText("You're in birth-control mode, so Ora isn't showing fertile-window timing — it doesn't meaningfully apply on hormonal contraception. Entries are simply logged for your own records.")
        state.goal == UserGoal.TTC ->
            WhyText("Well-timed intimacy gives healthy couples roughly a 25–30% chance of conceiving per cycle — so a fertile-window cycle without a pregnancy is completely normal, not a red flag. Most couples conceive within 6–12 months. If you've been trying for 12+ months (or 6+ months if you're over 35), a fertility check-up for both partners is a sensible next step.")
        else ->
            WhyText("Ora marks each entry against the fertile window of that cycle, so you can see timing patterns at a glance. Past cycles use your actual period dates, so those windows are accurate in hindsight.")
    }
    Spacer(Modifier.height(16.dp))
    if (loggedToday) {
        OutlinedButton(onClick = {}, enabled = false,
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("✓ Logged for today")
        }
    } else {
        PrimaryAction("Log intimacy for today", onLogIntimacy)
    }
    Spacer(Modifier.height(10.dp))
    Text("🔒 This stays on your phone, encrypted — never uploaded unless you turn on encrypted backup, and even then Ora's servers can't read it.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Reminders ──────────────────────────────────────────────────────────────────

@Composable
private fun RemindersSheet(state: TodayUiState, onToggle: (Boolean) -> Unit) {
    SheetHeader("🔔", "PERIOD REMINDER",
        if (state.reminderEnabled) "On" else "Off", MaterialTheme.colorScheme.primary,
        sub = if (state.reminderEnabled) "2 days before · ${state.reminderTime}" else "No reminder set")
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Remind me before my period", style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f))
        Switch(checked = state.reminderEnabled, onCheckedChange = onToggle)
    }
    Spacer(Modifier.height(8.dp))
    WhyText("Ora notifies you two days before your predicted period so nothing catches you off guard. As your predictions sharpen, the reminder timing adjusts automatically.")
    Spacer(Modifier.height(8.dp))
    Text("⏰ Custom reminder times are coming with Ora Plus.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Cycle health score + doctor-discussion guidance ─────────────────────────────

@Composable
private fun HealthScoreSheet(state: TodayUiState) {
    val score = state.healthScore
    if (score == null || !score.hasEnoughData) {
        InsufficientBlock("💯", "CYCLE HEALTH SCORE",
            "Log a couple of cycles plus a few days of symptoms, flow and sleep, and Ora will score your cycle health here — with patterns worth raising with a doctor.")
        return
    }
    val tint = when {
        score.total >= 85 -> ConfHigh
        score.total >= 70 -> PhaseFollicular
        score.total >= 55 -> ConfMedium
        else -> PhaseMenstrual
    }
    SheetHeader("💯", "CYCLE HEALTH SCORE", "${score.total}/100", tint, sub = score.headline)

    // Component breakdown bars
    score.components.forEach { c ->
        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("${c.emoji} ${c.label}", style = MaterialTheme.typography.bodyMedium)
                Text("${c.score}", style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            val barColor = when {
                c.score >= 80 -> ConfHigh; c.score >= 60 -> ConfMedium; else -> PhaseMenstrual
            }
            Box(
                Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    .background(barColor.copy(alpha = 0.15f))
            ) {
                Box(
                    Modifier.fillMaxWidth(c.score / 100f).height(8.dp)
                        .clip(RoundedCornerShape(4.dp)).background(barColor)
                )
            }
            Text(c.note, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    Spacer(Modifier.height(8.dp))
    Text("This is a wellness indicator from what you log — not a medical score.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)

    // Doctor-discussion guidance (non-diagnostic)
    if (state.guidance.isNotEmpty()) {
        Spacer(Modifier.height(18.dp))
        Text("🩺 WORTH DISCUSSING WITH A DOCTOR", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        state.guidance.forEach { g ->
            Surface(shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("${g.emoji} ${g.title}", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(g.body, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text("→ ${g.discuss}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Ora never diagnoses. These are patterns from your own logs to help you have a more informed conversation.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── Privacy dashboard ──────────────────────────────────────────────────────────

@Composable
private fun PrivacySheet(state: TodayUiState) {
    SheetHeader("🔒", "YOUR PRIVACY",
        if (state.syncEnabled) "Encrypted backup on" else "100% on this phone",
        PhaseLuteal)

    @Composable
    fun line(emoji: String, title: String, body: String) {
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(body, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    Text("WHAT LEAVES YOUR PHONE", style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    if (state.syncEnabled) {
        line("☁️", "Encrypted backup only",
            "Your data is encrypted on this device before upload. Ora's servers store an unreadable blob — we couldn't read or sell it if we tried.")
    } else {
        line("📵", "Nothing. Truly.",
            "Every period, symptom and note lives only on this phone. No account, no servers, no third parties.")
    }
    line("🚫", "No ads, ever", "We don't show ads and never share data with advertisers or data brokers.")
    line("🛡️", "No data sales", "Your health data is never sold. That's a promise, not a setting.")

    Spacer(Modifier.height(14.dp))
    Surface(shape = RoundedCornerShape(14.dp),
        color = PhaseLuteal.copy(alpha = 0.10f), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text("💛 Our free-forever pledge", style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold)
            Text("Tracking your cycle, symptoms and predictions will always be free. If we add premium extras later, the core tracker stays free — no bait-and-switch.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
