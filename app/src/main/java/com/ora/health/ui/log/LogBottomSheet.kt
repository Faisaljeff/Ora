package com.ora.health.ui.log

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.data.model.CervicalMucus
import com.ora.health.data.model.CommonSymptoms
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import com.ora.health.data.model.LhTestResult
import com.ora.health.data.model.MoodTag
import com.ora.health.domain.model.ConditionModes
import com.ora.health.domain.model.UserGoal
import com.ora.health.ui.theme.ConfHigh
import com.ora.health.ui.theme.ConfMedium
import com.ora.health.ui.theme.PhaseFollicular
import com.ora.health.ui.theme.PhaseMenstrual
import com.ora.health.ui.theme.PhaseOvulation
import com.ora.health.ui.theme.Rose300
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val SHEET_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, MMM d")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogBottomSheet(
    onDismiss: () -> Unit,
    viewModel: LogViewModel = hiltViewModel()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val conditions = prefs.conditions

    // Which day is being logged (today, yesterday, or any past day)
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isEditingExisting by remember { mutableStateOf(false) }

    // Core state
    var flow by remember { mutableStateOf<FlowIntensity?>(null) }
    var selectedSymptoms by remember { mutableStateOf<Set<String>>(emptySet()) }
    var symptomSeverities by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var selectedMoods by remember { mutableStateOf<Set<MoodTag>>(emptySet()) }
    var energy by remember { mutableIntStateOf(0) }      // 0 = unset, 1..5
    var bbt by remember { mutableStateOf("") }
    var sleep by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    // Pain
    var painLevel by remember { mutableIntStateOf(0) }
    var painLocations by remember { mutableStateOf<Set<String>>(emptySet()) }
    var painTriggers by remember { mutableStateOf<Set<String>>(emptySet()) }
    // TTC
    var cervicalMucus by remember { mutableStateOf<CervicalMucus?>(null) }
    var lhTest by remember { mutableStateOf(LhTestResult.NOT_TESTED) }
    // Heavy bleeding
    var productCount by remember { mutableIntStateOf(0) }
    var clots by remember { mutableStateOf(false) }
    var clotSize by remember { mutableStateOf("") }
    var flooding by remember { mutableStateOf(false) }
    var ironTaken by remember { mutableStateOf(false) }
    var ferritin by remember { mutableStateOf("") }
    // Perimenopause
    var hotFlashes by remember { mutableIntStateOf(0) }
    var nightSweats by remember { mutableStateOf(false) }
    // HA recovery
    var restDay by remember { mutableStateOf(false) }
    // Treatments
    var treatments by remember { mutableStateOf<Set<String>>(emptySet()) }
    // Intimacy
    var intimacy by remember { mutableStateOf(false) }

    val isTtc = (prefs.goal == UserGoal.TTC || prefs.goal == UserGoal.AVOID_PREGNANCY) && !prefs.teenMode
    val banner = ConditionModes.logBanner(conditions)
    val symptomChips = (CommonSymptoms.list + ConditionModes.extraSymptoms(conditions)).distinct()
    val treatmentOpts = ConditionModes.treatmentOptions(conditions)

    // Pre-fill from the saved log whenever the selected date changes —
    // re-opening the sheet edits the existing entry instead of starting blank.
    LaunchedEffect(selectedDate) {
        val existing = viewModel.logFor(selectedDate)
        isEditingExisting = existing != null
        if (existing != null) {
            flow = if (existing.flow == FlowIntensity.NONE) null else existing.flow
            selectedSymptoms = existing.symptomSet()
            symptomSeverities = existing.severityMap()
            selectedMoods = existing.moodSet()
            energy = existing.energyLevel ?: 0
            bbt = existing.bbt?.toString() ?: ""
            sleep = existing.sleepHours?.toString() ?: ""
            weight = existing.weightKg?.toString() ?: ""
            notes = existing.notes ?: ""
            painLevel = existing.painLevel ?: 0
            painLocations = existing.painLocationSet()
            painTriggers = existing.painTriggerSet()
            cervicalMucus = existing.cervicalMucus
            lhTest = existing.lhTest
            productCount = existing.productCount ?: 0
            clots = existing.passedClots
            clotSize = existing.clotSize
            flooding = existing.flooding
            ironTaken = existing.ironTaken
            ferritin = existing.ferritin?.toString() ?: ""
            hotFlashes = existing.hotFlashCount ?: 0
            nightSweats = existing.nightSweats
            restDay = existing.restDay
            treatments = existing.treatmentSet()
            intimacy = existing.intimacyLogged
        } else {
            flow = null; selectedSymptoms = emptySet(); symptomSeverities = emptyMap()
            selectedMoods = emptySet(); energy = 0
            bbt = ""; sleep = ""; weight = ""; notes = ""
            painLevel = 0; painLocations = emptySet(); painTriggers = emptySet()
            cervicalMucus = null; lhTest = LhTestResult.NOT_TESTED
            productCount = 0; clots = false; clotSize = ""; flooding = false; ironTaken = false; ferritin = ""
            hotFlashes = 0; nightSweats = false; restDay = false; treatments = emptySet()
            intimacy = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // ── Header ────────────────────────────────────────────────────────
            Text(
                if (selectedDate == LocalDate.now()) "How are you today?" else "Filling in a past day",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(selectedDate.format(SHEET_DATE_FMT),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isEditingExisting) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text("✓ editing saved log",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Date selector: Today / Yesterday / any past day ───────────────
            DateSelectorRow(
                selected = selectedDate,
                onPick = { selectedDate = it },
                onCustom = { showDatePicker = true }
            )

            if (banner != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🌱", fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(banner, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // ── Flow: visual droplet selector ─────────────────────────────────
            SectionCard(emoji = "🩸", title = "Flow", tint = PhaseMenstrual) {
                FlowSelector(selected = flow, onSelect = { picked ->
                    flow = if (flow == picked) null else picked
                })
            }

            // ── Heavy bleeding mode ───────────────────────────────────────────
            if (ConditionModes.showHeavyBleeding(conditions)) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "💧", title = "Blood loss & iron", tint = PhaseMenstrual) {
                    CounterRow("Pads / tampons today", productCount) { productCount = it }
                    ToggleRow("Passed clots", clots) {
                        clots = it
                        if (!it) clotSize = ""
                    }
                    if (clots) {
                        SubLabel("Largest clot")
                        EmojiChipFlow(
                            options = listOf("Small", "Coin-sized", "Larger than a coin"),
                            selected = if (clotSize.isBlank()) emptySet() else setOf(clotSize),
                            emojiFor = { null }
                        ) { picked -> clotSize = if (clotSize == picked) "" else picked }
                        Spacer(Modifier.height(4.dp))
                    }
                    ToggleRow("Flooding / leak-through", flooding) { flooding = it }
                    Spacer(Modifier.height(6.dp))
                    ToggleRow("Took iron supplement 💊", ironTaken) { ironTaken = it }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(ferritin, { ferritin = it },
                        label = { Text("Ferritin (ng/mL) — if recently tested") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Mood: emoji faces ─────────────────────────────────────────────
            SectionCard(emoji = "💭", title = "Mood", tint = MaterialTheme.colorScheme.primary) {
                MoodSelector(selectedMoods) { m ->
                    selectedMoods = if (m in selectedMoods) selectedMoods - m else selectedMoods + m
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Intimacy (sensitive — stays on device, opt-in by nature) ──────
            if (!prefs.teenMode) {
                SectionCard(emoji = "🤍", title = "Intimacy", tint = Rose300) {
                    ToggleRow("Intimacy on this day", intimacy) { intimacy = it }
                    Text(
                        "🔒 Stays on your phone. Ora only uses it to show timing vs your fertile window.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Symptoms: emoji pills + optional severity ─────────────────────
            SectionCard(emoji = "🩹", title = "Symptoms", tint = PhaseOvulation) {
                EmojiChipFlow(
                    options = symptomChips,
                    selected = selectedSymptoms,
                    emojiFor = ::symptomEmoji
                ) { s ->
                    selectedSymptoms = if (s in selectedSymptoms) {
                        symptomSeverities = symptomSeverities - s   // drop severity when deselected
                        selectedSymptoms - s
                    } else selectedSymptoms + s
                }
                if (selectedSymptoms.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    SubLabel("How bad? (optional — tap to rate)")
                    selectedSymptoms.sorted().forEach { symptom ->
                        SeverityRow(
                            label = symptom,
                            level = symptomSeverities[symptom],
                            onLevel = { lvl ->
                                symptomSeverities = if (symptomSeverities[symptom] == lvl)
                                    symptomSeverities - symptom
                                else symptomSeverities + (symptom to lvl)
                            }
                        )
                    }
                }
            }

            // ── Pain (pelvic pain / endo / PMDD) ──────────────────────────────
            if (ConditionModes.showPainSlider(conditions)) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "⚡", title = "Pain", tint = PhaseMenstrual) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Level", style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f))
                        Surface(
                            shape = CircleShape,
                            color = painBadgeColor(painLevel).copy(alpha = 0.15f)
                        ) {
                            Text("$painLevel/10",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = painBadgeColor(painLevel),
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Slider(value = painLevel.toFloat(), onValueChange = { painLevel = it.toInt() },
                        valueRange = 0f..10f, steps = 9)
                    if (ConditionModes.showPelvicPain(conditions)) {
                        Spacer(Modifier.height(6.dp))
                        SubLabel("📍 Where")
                        EmojiChipFlow(ConditionModes.PAIN_LOCATIONS, painLocations, { null }) { l ->
                            painLocations = if (l in painLocations) painLocations - l else painLocations + l
                        }
                        Spacer(Modifier.height(10.dp))
                        SubLabel("🎯 Triggered by")
                        EmojiChipFlow(ConditionModes.PAIN_TRIGGERS, painTriggers, { null }) { t ->
                            painTriggers = if (t in painTriggers) painTriggers - t else painTriggers + t
                        }
                    }
                }
            } else if (ConditionModes.showPelvicPain(conditions)) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "📍", title = "Pain mapping", tint = PhaseMenstrual) {
                    SubLabel("Where")
                    EmojiChipFlow(ConditionModes.PAIN_LOCATIONS, painLocations, { null }) { l ->
                        painLocations = if (l in painLocations) painLocations - l else painLocations + l
                    }
                    Spacer(Modifier.height(10.dp))
                    SubLabel("Triggered by")
                    EmojiChipFlow(ConditionModes.PAIN_TRIGGERS, painTriggers, { null }) { t ->
                        painTriggers = if (t in painTriggers) painTriggers - t else painTriggers + t
                    }
                }
            }

            // ── Perimenopause mode ────────────────────────────────────────────
            if (ConditionModes.showPerimenopause(conditions)) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "🔥", title = "Hot flashes & sweats", tint = PhaseOvulation) {
                    CounterRow("Hot flashes today", hotFlashes) { hotFlashes = it }
                    ToggleRow("Night sweats", nightSweats) { nightSweats = it }
                }
            }

            // ── HA recovery mode ──────────────────────────────────────────────
            if (ConditionModes.showRecovery(conditions)) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "🌱", title = "Recovery", tint = ConfHigh) {
                    ToggleRow("Rest day (no intense exercise)", restDay) { restDay = it }
                    Text("Cervical mucus and BBT below are great recovery signals to log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // ── Treatments ────────────────────────────────────────────────────
            if (treatmentOpts.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SectionCard(emoji = "💊", title = "Relief tried", tint = PhaseFollicular) {
                    EmojiChipFlow(treatmentOpts, treatments, { null }) { t ->
                        treatments = if (t in treatments) treatments - t else treatments + t
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Energy: tappable battery meter ────────────────────────────────
            SectionCard(emoji = "🔋", title = "Energy", tint = PhaseFollicular) {
                EnergyMeter(level = energy, onLevel = { energy = if (energy == it) 0 else it })
            }

            // ── Fertility signs ───────────────────────────────────────────────
            if (isTtc || ConditionModes.showRecovery(conditions)) {
                Spacer(Modifier.height(12.dp))
                val title = if (isTtc) "Fertility signs" else "Cervical mucus (recovery signal)"
                SectionCard(emoji = "🌸", title = title, tint = PhaseOvulation) {
                    SubLabel("Cervical mucus")
                    EmojiChipFlow(
                        options = CervicalMucus.entries.map { it.display() },
                        selected = cervicalMucus?.display()?.let { setOf(it) } ?: emptySet(),
                        emojiFor = ::mucusEmoji
                    ) { picked ->
                        val cm = CervicalMucus.entries.first { it.display() == picked }
                        cervicalMucus = if (cervicalMucus == cm) null else cm
                    }
                    if (isTtc) {
                        Spacer(Modifier.height(10.dp))
                        SubLabel("LH (ovulation) test")
                        EmojiChipFlow(
                            options = listOf("Negative", "Positive"),
                            selected = if (lhTest == LhTestResult.NOT_TESTED) emptySet()
                            else setOf(lhTest.name.lowercase().replaceFirstChar { it.uppercase() }),
                            emojiFor = { if (it == "Positive") "➕" else "➖" }
                        ) { picked ->
                            val r = LhTestResult.valueOf(picked.uppercase())
                            lhTest = if (lhTest == r) LhTestResult.NOT_TESTED else r
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Vitals & notes ────────────────────────────────────────────────
            SectionCard(emoji = "🌡️", title = "Vitals & notes", tint = MaterialTheme.colorScheme.primary) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(bbt, { bbt = it }, label = { Text("BBT (°C)") },
                        placeholder = { Text("36.5") }, shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(sleep, { sleep = it }, label = { Text("Sleep (hrs)") },
                        placeholder = { Text("8") }, shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f), singleLine = true)
                }
                // HA recovery deliberately omits weight to avoid obsessive tracking
                if (!ConditionModes.showRecovery(conditions)) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(weight, { weight = it },
                        label = { Text("Weight (kg) — optional") }, shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes 📝") },
                    placeholder = { Text("Anything else to remember") }, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
            }

            Spacer(Modifier.height(22.dp))

            // ── Save ──────────────────────────────────────────────────────────
            Button(
                onClick = {
                    viewModel.saveLog(
                        DailyLog(
                            date = selectedDate,
                            flow = flow ?: FlowIntensity.NONE,
                            symptoms = selectedSymptoms.joinToString(","),
                            symptomSeverities = symptomSeverities
                                .filterKeys { it in selectedSymptoms }
                                .entries.joinToString(",") { "${it.key}:${it.value}" },
                            moods = selectedMoods.joinToString(",") { it.name },
                            energyLevel = if (energy > 0) energy else null,
                            bbt = bbt.toFloatOrNull(),
                            weightKg = weight.toFloatOrNull(),
                            sleepHours = sleep.toFloatOrNull(),
                            cervicalMucus = cervicalMucus,
                            lhTest = lhTest,
                            intimacyLogged = intimacy,
                            painLevel = if (ConditionModes.showPainSlider(conditions) && painLevel > 0) painLevel else null,
                            productCount = if (ConditionModes.showHeavyBleeding(conditions) && productCount > 0) productCount else null,
                            passedClots = clots,
                            clotSize = clotSize,
                            flooding = flooding,
                            ironTaken = ironTaken,
                            ferritin = ferritin.toFloatOrNull(),
                            painLocations = painLocations.joinToString(","),
                            painTriggers = painTriggers.joinToString(","),
                            treatments = treatments.joinToString(","),
                            hotFlashCount = if (ConditionModes.showPerimenopause(conditions) && hotFlashes > 0) hotFlashes else null,
                            nightSweats = nightSweats,
                            restDay = restDay,
                            notes = notes.ifBlank { null }
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(
                        Brush.horizontalGradient(
                            listOf(MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.82f))
                        )
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    if (isEditingExisting) "Update log  ✓" else "Save log  ✓",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        selectedDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// ── Date selector chips ────────────────────────────────────────────────────────

@Composable
private fun DateSelectorRow(
    selected: LocalDate,
    onPick: (LocalDate) -> Unit,
    onCustom: () -> Unit
) {
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)
    val isCustom = selected != today && selected != yesterday
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateChip("Today", selected == today) { onPick(today) }
        DateChip("Yesterday", selected == yesterday) { onPick(yesterday) }
        DateChip(
            if (isCustom) "📅 ${selected.format(DateTimeFormatter.ofPattern("MMM d"))}" else "📅 Pick a day",
            isCustom, onCustom
        )
    }
}

@Composable
private fun DateChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onClick() }
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** One symptom + a mild/moderate/severe selector. Tapping the active level clears it. */
@Composable
private fun SeverityRow(label: String, level: Int?, onLevel: (Int) -> Unit) {
    val levels = listOf(1 to "Mild", 2 to "Moderate", 3 to "Severe")
    val colors = listOf(ConfHigh, ConfMedium, PhaseMenstrual)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            levels.forEachIndexed { idx, (lvl, name) ->
                val selected = level == lvl
                val c = colors[idx]
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) c.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) c else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onLevel(lvl) }
                ) {
                    Text(name,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) c else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

// ── Section card: soft tinted container with emoji header ──────────────────────

@Composable
private fun SectionCard(
    emoji: String,
    title: String,
    tint: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = tint.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.10f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SubLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp))
}

// ── Flow selector: droplets that grow with intensity ───────────────────────────

@Composable
private fun FlowSelector(selected: FlowIntensity?, onSelect: (FlowIntensity) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FlowIntensity.entries.forEach { intensity ->
            val isSel = selected == intensity
            val scale by animateFloatAsState(
                targetValue = if (isSel) 1.08f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "flowScale"
            )
            val bg by animateColorAsState(
                targetValue = if (isSel) PhaseMenstrual.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                label = "flowBg"
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(
                    1.5.dp,
                    if (isSel) PhaseMenstrual else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(intensity) }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 10.dp)
                ) {
                    Canvas(Modifier.size(30.dp)) {
                        if (intensity == FlowIntensity.NONE) {
                            drawCircle(
                                color = if (isSel) PhaseMenstrual else PhaseMenstrual.copy(alpha = 0.35f),
                                radius = size.minDimension * 0.26f,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        } else {
                            val factor = when (intensity) {
                                FlowIntensity.SPOTTING -> 0.45f
                                FlowIntensity.LIGHT -> 0.62f
                                FlowIntensity.MEDIUM -> 0.80f
                                else -> 1.0f
                            }
                            drawDroplet(
                                color = if (isSel) PhaseMenstrual else PhaseMenstrual.copy(alpha = 0.35f),
                                factor = factor
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        intensity.display(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        color = if (isSel) PhaseMenstrual
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDroplet(color: Color, factor: Float) {
    val r = size.minDimension * 0.26f * factor
    val cx = size.width / 2
    val cy = size.height * 0.58f
    val path = Path().apply {
        moveTo(cx, cy - 2.1f * r)                                              // tip
        cubicTo(cx + 0.12f * r, cy - 1.2f * r, cx + r, cy - 0.85f * r, cx + r, cy)
        arcTo(Rect(cx - r, cy - r, cx + r, cy + r), 0f, 180f, false)           // round bottom
        cubicTo(cx - r, cy - 0.85f * r, cx - 0.12f * r, cy - 1.2f * r, cx, cy - 2.1f * r)
        close()
    }
    drawPath(path, color)
}

// ── Mood selector: emoji faces ─────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodSelector(selected: Set<MoodTag>, onToggle: (MoodTag) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MoodTag.entries.forEach { mood ->
            val isSel = mood in selected
            val scale by animateFloatAsState(
                targetValue = if (isSel) 1.1f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "moodScale"
            )
            val accent = MaterialTheme.colorScheme.primary
            val bg by animateColorAsState(
                targetValue = if (isSel) accent.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                label = "moodBg"
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = bg,
                    border = BorderStroke(1.5.dp,
                        if (isSel) accent else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(54.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(CircleShape)
                        .clickable { onToggle(mood) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(moodEmoji(mood), fontSize = 24.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(mood.display(), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp,
                    color = if (isSel) accent else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Emoji chip flow (symptoms, treatments, mucus, locations…) ──────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmojiChipFlow(
    options: List<String>,
    selected: Set<String>,
    emojiFor: (String) -> String?,
    onToggle: (String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { opt ->
            val isSel = opt in selected
            val bg by animateColorAsState(
                targetValue = if (isSel) accent.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surface,
                label = "chipBg"
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = bg,
                border = BorderStroke(1.dp,
                    if (isSel) accent else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onToggle(opt) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    emojiFor(opt)?.let {
                        Text(it, fontSize = 14.sp)
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        opt,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSel) accent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ── Energy meter: 5 tappable segments ──────────────────────────────────────────

@Composable
private fun EnergyMeter(level: Int, onLevel: (Int) -> Unit) {
    val colors = listOf(PhaseMenstrual, ConfMedium, PhaseOvulation, PhaseFollicular, ConfHigh)
    val labels = listOf("Running on empty", "Low", "Okay", "Good", "Fully charged ⚡")
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            (1..5).forEach { i ->
                val active = level >= i
                val fill by animateColorAsState(
                    targetValue = if (active) colors[level - 1]
                    else MaterialTheme.colorScheme.surfaceVariant,
                    label = "energySeg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(fill)
                        .clickable { onLevel(i) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (level == 0) "Tap to set your energy" else labels[level - 1],
            style = MaterialTheme.typography.bodySmall,
            color = if (level == 0) MaterialTheme.colorScheme.onSurfaceVariant else colors[level - 1],
            fontWeight = if (level == 0) FontWeight.Normal else FontWeight.SemiBold
        )
    }
}

// ── Small reusable rows ────────────────────────────────────────────────────────

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun CounterRow(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CounterButton("−") { if (value > 0) onChange(value - 1) }
            Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            CounterButton("+") { onChange(value + 1) }
        }
    }
}

@Composable
private fun CounterButton(symbol: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
        modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

private fun painBadgeColor(level: Int): Color = when {
    level == 0 -> PhaseFollicular
    level <= 3 -> ConfMedium
    level <= 6 -> PhaseOvulation
    else -> PhaseMenstrual
}

// ── Emoji + display-name maps ──────────────────────────────────────────────────

private fun moodEmoji(mood: MoodTag): String = when (mood) {
    MoodTag.HAPPY -> "😊"
    MoodTag.CALM -> "😌"
    MoodTag.SAD -> "😢"
    MoodTag.ANXIOUS -> "😟"
    MoodTag.IRRITABLE -> "😠"
    MoodTag.ENERGETIC -> "⚡"
    MoodTag.TIRED -> "😴"
    MoodTag.EMOTIONAL -> "🥺"
}

private fun symptomEmoji(symptom: String): String? = when (symptom) {
    "Cramps" -> "💢"
    "Headache" -> "🤕"
    "Migraine" -> "🤯"
    "Bloating" -> "🎈"
    "Acne", "Acne flare" -> "🧴"
    "Breast tenderness" -> "💗"
    "Fatigue", "Low energy" -> "🪫"
    "Nausea" -> "🤢"
    "Dizziness" -> "💫"
    "Digestive issues" -> "🚽"
    "Back pain" -> "🦴"
    "Mood swings" -> "🎭"
    "Anxiety" -> "🫨"
    "Depression" -> "🌧️"
    "Stress" -> "😵‍💫"
    "Irritability" -> "😤"
    "Low motivation" -> "🦥"
    "Low libido" -> "🌑"
    "High libido" -> "🔥"
    "Food cravings" -> "🍫"
    "Sugar cravings" -> "🍬"
    "Insomnia" -> "🌙"
    "Spotting" -> "🩸"
    "Hot flashes" -> "🔥"
    "Night sweats" -> "💦"
    "Vaginal dryness" -> "🏜️"
    "Joint aches" -> "🦵"
    "Brain fog" -> "🌫️"
    "Joint pain" -> "🦵"
    "Hair loss" -> "💇"
    "Excess hair growth" -> "🧬"
    "Cold hands/feet" -> "🧊"
    "Increased hunger" -> "🍽️"
    "Tearfulness" -> "🥲"
    "Social withdrawal" -> "🚪"
    "Hopelessness" -> "🌧️"
    "Rage" -> "🌋"
    "Overwhelm" -> "🌊"
    else -> null
}

private fun mucusEmoji(name: String): String? = when (name) {
    "Dry" -> "🏜️"
    "Sticky" -> "🍯"
    "Creamy" -> "🥛"
    "Watery" -> "💧"
    "Egg white" -> "🥚"
    else -> null
}

private fun FlowIntensity.display() = name.lowercase().replaceFirstChar { it.uppercase() }
private fun MoodTag.display() = name.lowercase().replaceFirstChar { it.uppercase() }
private fun CervicalMucus.display() = name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
