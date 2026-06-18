package com.ora.health.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.data.model.MedicationType
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.LifeState
import com.ora.health.domain.model.UserGoal
import com.ora.health.ui.theme.ConfLow
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val APPT_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onOpenBackup: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val medications by viewModel.medications.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showGoalSheet by remember { mutableStateOf(false) }
    var showConditionSheet by remember { mutableStateOf(false) }
    var showLifeStateSheet by remember { mutableStateOf(false) }
    var showMedSheet by remember { mutableStateOf(false) }
    var showApptPicker by remember { mutableStateOf(false) }
    val snackbarHost = remember { SnackbarHostState() }
    val context = LocalContext.current

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.importFromUri(uri) }

    LaunchedEffect(Unit) {
        viewModel.exportEvent.collect { event ->
            when (event) {
                is ExportEvent.Ready -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = event.mimeType
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share health report"))
                }
                is ExportEvent.Error -> snackbarHost.showSnackbar(event.message)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.importEvent.collect { event ->
            when (event) {
                is ImportEvent.Done -> snackbarHost.showSnackbar(
                    if (event.count > 0) "Imported ${event.count} period${if (event.count > 1) "s" else ""} 🎉"
                    else "No new periods found to import"
                )
                is ImportEvent.Error -> snackbarHost.showSnackbar(event.message)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Me", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
        }

        // ── My setup ──────────────────────────────────────────────────────────
        item {
            SectionCard("My setup") {
                SettingRow(
                    icon = Icons.Outlined.Tune,
                    title = "Goal",
                    subtitle = prefs?.goal?.label ?: "Understand my body",
                    onClick = { showGoalSheet = true }
                )
                SettingRow(
                    icon = Icons.Outlined.Tune,
                    title = "Conditions",
                    subtitle = prefs?.conditions?.joinToString(", ") { it.label }
                        ?.ifBlank { "None selected" } ?: "None selected",
                    onClick = { showConditionSheet = true }
                )
                SettingRow(
                    icon = Icons.Outlined.Favorite,
                    title = "Life stage",
                    subtitle = (prefs?.lifeState ?: LifeState.CYCLING).let { "${it.emoji} ${it.label}" },
                    onClick = { showLifeStateSheet = true }
                )
                SettingRow(
                    icon = Icons.Outlined.School,
                    title = "Teen mode",
                    subtitle = "Gentler, education-first. Hides fertility & intimacy tracking",
                    trailing = {
                        Switch(
                            checked = prefs?.teenMode ?: false,
                            onCheckedChange = { viewModel.toggleTeenMode(it) }
                        )
                    }
                )
            }
        }

        // ── Birth control ─────────────────────────────────────────────────────
        item {
            SectionCard("Birth control") {
                SettingRow(
                    icon = Icons.Outlined.Medication,
                    title = "On hormonal birth control",
                    subtitle = "Hides fertile-window estimates (they don't apply on the pill)",
                    trailing = {
                        Switch(
                            checked = prefs?.birthControlMode ?: false,
                            onCheckedChange = { viewModel.toggleBirthControlMode(it) }
                        )
                    }
                )
                if (prefs?.birthControlMode == true) {
                    SettingRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Daily pill reminder",
                        subtitle = if (prefs?.pillReminderEnabled == true)
                            "On — ${prefs?.pillReminderTime}" else "Off",
                        trailing = {
                            Switch(
                                checked = prefs?.pillReminderEnabled ?: false,
                                onCheckedChange = { viewModel.togglePillReminder(it) }
                            )
                        }
                    )
                }
            }
        }

        // ── Notifications ─────────────────────────────────────────────────────
        item {
            SectionCard("Notifications") {
                SettingRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Period reminder",
                    subtitle = if (prefs?.reminderEnabled == true)
                        "On — ${prefs?.reminderTime}" else "Off — tap to enable",
                    trailing = {
                        Switch(
                            checked = prefs?.reminderEnabled ?: false,
                            onCheckedChange = { viewModel.toggleReminder(it) }
                        )
                    }
                )
                if (prefs?.teenMode != true && prefs?.birthControlMode != true) {
                    SettingRow(
                        icon = Icons.Outlined.CalendarMonth,
                        title = "Ovulation reminder",
                        subtitle = "A heads-up when your fertile window opens",
                        trailing = {
                            Switch(
                                checked = prefs?.ovulationReminderEnabled ?: false,
                                onCheckedChange = { viewModel.toggleOvulationReminder(it) }
                            )
                        }
                    )
                }
                SettingRow(
                    icon = Icons.Outlined.WaterDrop,
                    title = "Water reminder",
                    subtitle = "Gentle hydration nudges through the day",
                    trailing = {
                        Switch(
                            checked = prefs?.waterReminderEnabled ?: false,
                            onCheckedChange = { viewModel.toggleWaterReminder(it) }
                        )
                    }
                )
                SettingRow(
                    icon = Icons.Outlined.Event,
                    title = "Doctor appointment",
                    subtitle = (prefs?.doctorAppointmentAt ?: 0L).let { at ->
                        if (at > 0L) "Reminder set for ${Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDate().format(APPT_FMT)}"
                        else "None — tap to set one"
                    },
                    onClick = { showApptPicker = true }
                )
                SettingRow(
                    icon = Icons.Outlined.VisibilityOff,
                    title = "Discreet notifications",
                    subtitle = "Neutral wording — nothing about periods shows on your lock screen",
                    trailing = {
                        Switch(
                            checked = prefs?.discreetNotifications ?: false,
                            onCheckedChange = { viewModel.toggleDiscreetNotifications(it) }
                        )
                    }
                )
            }
        }

        // ── Medications & supplements ──────────────────────────────────────────
        item {
            SectionCard("Medications & supplements") {
                medications.forEach { med ->
                    SettingRow(
                        icon = Icons.Outlined.Medication,
                        title = "${med.type.emoji} ${med.name}",
                        subtitle = "${med.type.label} · daily at ${med.timeOfDay}",
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = med.reminderEnabled,
                                    onCheckedChange = { viewModel.toggleMedicationReminder(med, it) }
                                )
                                IconButton(onClick = { viewModel.deleteMedication(med) }) {
                                    Icon(Icons.Outlined.DeleteForever, contentDescription = "Remove",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    )
                }
                SettingRow(
                    icon = Icons.Outlined.Add,
                    title = "Add medication or supplement",
                    subtitle = "Daily reminder — birth control, iron, painkillers, vitamins…",
                    onClick = { showMedSheet = true }
                )
            }
        }

        // ── Privacy & data ────────────────────────────────────────────────────
        item {
            SectionCard("Privacy & data") {
                SettingRow(
                    icon = Icons.Outlined.Lock,
                    title = "App lock",
                    subtitle = if (prefs?.appLockEnabled == true) "Biometric / PIN on" else "Off",
                    trailing = {
                        Switch(
                            checked = prefs?.appLockEnabled ?: false,
                            onCheckedChange = { viewModel.toggleAppLock(it) }
                        )
                    }
                )
                SettingRow(
                    icon = Icons.Outlined.TableChart,
                    title = "Export as CSV",
                    subtitle = "Spreadsheet — for your own records or doctor",
                    onClick = { viewModel.exportCsv() }
                )
                SettingRow(
                    icon = Icons.Outlined.PictureAsPdf,
                    title = "Export as PDF",
                    subtitle = "Formatted clinician report",
                    onClick = { viewModel.exportPdf() }
                )
                SettingRow(
                    icon = Icons.Outlined.FileUpload,
                    title = "Import from another app",
                    subtitle = "Bring period history from Flo, Clue or a CSV export",
                    onClick = { importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*")) }
                )
                SettingRow(
                    icon = Icons.Outlined.CloudSync,
                    title = "Encrypted backup & sync",
                    subtitle = if (prefs?.syncEnabled == true)
                        "On — end-to-end encrypted" else "Off — set up zero-knowledge backup",
                    onClick = onOpenBackup
                )
                SettingRow(
                    icon = Icons.Outlined.Shield,
                    title = "Our privacy promise",
                    subtitle = "What Ora stores and what it never touches",
                    onClick = { /* TODO: show policy sheet */ }
                )
            }
        }

        // ── Danger zone ───────────────────────────────────────────────────────
        item {
            SectionCard("Danger zone") {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Permanently removes all cycles, logs, and settings from this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ConfLow.copy(alpha = 0.1f),
                            contentColor = ConfLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null)
                        Text("  Delete all my data")
                    }
                }
            }
        }

        item {
            Text(
                "Ora v1.0.0  •  No ads  •  No data sales  •  Local-first",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    SnackbarHost(hostState = snackbarHost)

    // ── Goal picker sheet ─────────────────────────────────────────────────────
    if (showGoalSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGoalSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Your goal", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                UserGoal.entries.forEach { goal ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                viewModel.updateGoal(goal)
                                showGoalSheet = false
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.label, style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (prefs?.goal == goal) FontWeight.Bold else FontWeight.Normal,
                                color = if (prefs?.goal == goal) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground)
                            Text(goal.description, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Condition picker sheet ────────────────────────────────────────────────
    if (showConditionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConditionSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Conditions", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Text("These adapt what Ora tracks in your daily log.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Condition.entries.forEach { condition ->
                    val isSelected = condition in (prefs?.conditions ?: emptySet())
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { viewModel.toggleCondition(condition) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(condition.label, style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground)
                        Switch(checked = isSelected, onCheckedChange = { viewModel.toggleCondition(condition) })
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    // ── Life-stage picker sheet ───────────────────────────────────────────────
    if (showLifeStateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLifeStateSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Life stage", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Text("Pausing keeps every bit of your data — it just stops predictions and reminders until you're ready.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                LifeState.entries.forEach { stage ->
                    val isSelected = (prefs?.lifeState ?: LifeState.CYCLING) == stage
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                viewModel.setLifeState(stage)
                                showLifeStateSheet = false
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stage.emoji, modifier = Modifier.padding(end = 12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stage.label, style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground)
                            Text(stage.blurb, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ── Add-medication sheet ──────────────────────────────────────────────────
    if (showMedSheet) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(MedicationType.SUPPLEMENT) }
        var time by remember { mutableStateOf("09:00") }
        ModalBottomSheet(
            onDismissRequest = { showMedSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Add medication", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name (e.g. Iron, Vitamin D, the pill)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Type", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MedicationType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text("${t.emoji} ${t.label}") }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Daily reminder time (HH:mm)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        viewModel.addMedication(name, type, time.ifBlank { "09:00" })
                        showMedSheet = false
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add") }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ── Appointment date picker ───────────────────────────────────────────────
    if (showApptPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (prefs?.doctorAppointmentAt ?: 0L)
                .takeIf { it > 0L } ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showApptPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        // Fire reminder at 09:00 local on the chosen day.
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        val at = date.atTime(9, 0).atZone(ZoneId.systemDefault())
                            .toInstant().toEpochMilli()
                        viewModel.setDoctorAppointment(at, "Doctor appointment")
                    }
                    showApptPicker = false
                }) { Text("Set reminder") }
            },
            dismissButton = {
                Row {
                    if ((prefs?.doctorAppointmentAt ?: 0L) > 0L) {
                        TextButton(onClick = {
                            viewModel.clearDoctorAppointment(); showApptPicker = false
                        }) { Text("Clear") }
                    }
                    TextButton(onClick = { showApptPicker = false }) { Text("Cancel") }
                }
            }
        ) { DatePicker(state = pickerState) }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete all data?") },
            text = {
                Text("This permanently removes all your cycles, logs, and settings from this device. It cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllData()
                    showDeleteConfirm = false
                }) { Text("Delete", color = ConfLow) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

// ── Reusable components ───────────────────────────────────────────────────────

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(4.dp)) { content() }
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(Icons.AutoMirrored.Outlined.NavigateNext, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
