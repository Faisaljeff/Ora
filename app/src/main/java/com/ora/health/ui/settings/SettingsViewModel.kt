package com.ora.health.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.export.ExportManager
import com.ora.health.data.export.ImportManager
import com.ora.health.data.model.Medication
import com.ora.health.data.model.MedicationType
import com.ora.health.data.repository.CycleRepository
import com.ora.health.data.repository.MedicationRepository
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.LifeState
import com.ora.health.domain.model.UserGoal
import com.ora.health.domain.prediction.PredictionEngine
import com.ora.health.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ExportEvent {
    data class Ready(val uri: Uri, val mimeType: String) : ExportEvent()
    data class Error(val message: String) : ExportEvent()
}

sealed class ImportEvent {
    data class Done(val count: Int) : ImportEvent()
    data class Error(val message: String) : ImportEvent()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefsRepo: UserPreferencesRepository,
    private val cycleRepo: CycleRepository,
    private val medicationRepo: MedicationRepository,
    private val exportManager: ExportManager,
    private val importManager: ImportManager,
    private val reminderScheduler: ReminderScheduler,
    private val predictionEngine: PredictionEngine
) : ViewModel() {

    val preferences = prefsRepo.preferences.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), null
    )

    val medications = medicationRepo.medications.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    private val _exportEvent = MutableSharedFlow<ExportEvent>()
    val exportEvent: SharedFlow<ExportEvent> = _exportEvent.asSharedFlow()

    private val _importEvent = MutableSharedFlow<ImportEvent>()
    val importEvent: SharedFlow<ImportEvent> = _importEvent.asSharedFlow()

    fun toggleAppLock(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAppLock(enabled)
    }

    fun toggleReminder(enabled: Boolean) = viewModelScope.launch {
        val prefs = prefsRepo.preferences.first()
        prefsRepo.setReminder(enabled, prefs.reminderTime)
        // Immediately re-evaluate the scheduled reminder
        val prediction = predictionEngine.predict(cycleRepo.cycleHistory.first())
        reminderScheduler.reschedule(
            prediction, enabled && !prefs.lifeState.pausesCycle, prefs.discreetNotifications
        )
    }

    fun toggleDiscreetNotifications(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setDiscreetNotifications(enabled)
        // Re-arm reminders so the new wording takes effect immediately.
        val prefs = prefsRepo.preferences.first()
        val prediction = predictionEngine.predict(cycleRepo.cycleHistory.first())
        reminderScheduler.reschedule(
            prediction, prefs.reminderEnabled && !prefs.lifeState.pausesCycle, enabled
        )
        reminderScheduler.schedulePillReminder(
            prefs.birthControlMode && prefs.pillReminderEnabled, prefs.pillReminderTime, enabled
        )
    }

    fun setLifeState(state: LifeState) = viewModelScope.launch {
        prefsRepo.setLifeState(state)
        val prefs = prefsRepo.preferences.first()
        val prediction = predictionEngine.predict(cycleRepo.cycleHistory.first())
        reminderScheduler.reschedule(
            prediction, prefs.reminderEnabled && !state.pausesCycle, prefs.discreetNotifications
        )
    }

    fun toggleBirthControlMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setBirthControlMode(enabled)
        val prefs = prefsRepo.preferences.first()
        reminderScheduler.schedulePillReminder(
            enabled && prefs.pillReminderEnabled, prefs.pillReminderTime, prefs.discreetNotifications
        )
    }

    fun togglePillReminder(enabled: Boolean) = viewModelScope.launch {
        val prefs = prefsRepo.preferences.first()
        prefsRepo.setPillReminder(enabled, prefs.pillReminderTime)
        reminderScheduler.schedulePillReminder(
            prefs.birthControlMode && enabled, prefs.pillReminderTime, prefs.discreetNotifications
        )
    }

    fun toggleTeenMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setTeenMode(enabled)
    }

    fun toggleOvulationReminder(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setOvulationReminder(enabled)
        val prefs = prefsRepo.preferences.first()
        val prediction = predictionEngine.predict(cycleRepo.cycleHistory.first())
        reminderScheduler.scheduleOvulationReminder(
            prediction,
            enabled && !prefs.lifeState.pausesCycle && !prefs.birthControlMode && !prefs.teenMode,
            prefs.discreetNotifications
        )
    }

    fun toggleWaterReminder(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setWaterReminder(enabled)
        val prefs = prefsRepo.preferences.first()
        reminderScheduler.scheduleWaterReminder(enabled, prefs.discreetNotifications)
    }

    fun setDoctorAppointment(epochMillis: Long, label: String) = viewModelScope.launch {
        prefsRepo.setDoctorAppointment(epochMillis, label)
        val prefs = prefsRepo.preferences.first()
        reminderScheduler.scheduleDoctorReminder(epochMillis, label, prefs.discreetNotifications)
    }

    fun clearDoctorAppointment() = viewModelScope.launch {
        prefsRepo.setDoctorAppointment(0L, "")
        reminderScheduler.scheduleDoctorReminder(0L, "", false)
    }

    // ── Medications ─────────────────────────────────────────────────────────────

    fun addMedication(name: String, type: MedicationType, time: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        val id = medicationRepo.upsert(Medication(name = name.trim(), type = type, timeOfDay = time))
        val prefs = prefsRepo.preferences.first()
        reminderScheduler.scheduleMedicationReminder(id, name.trim(), time, true, prefs.discreetNotifications)
    }

    fun toggleMedicationReminder(med: Medication, enabled: Boolean) = viewModelScope.launch {
        medicationRepo.upsert(med.copy(reminderEnabled = enabled))
        val prefs = prefsRepo.preferences.first()
        reminderScheduler.scheduleMedicationReminder(med.id, med.name, med.timeOfDay, enabled, prefs.discreetNotifications)
    }

    fun deleteMedication(med: Medication) = viewModelScope.launch {
        reminderScheduler.cancelMedicationReminder(med.id)
        medicationRepo.delete(med)
    }

    fun importFromUri(uri: Uri) = viewModelScope.launch {
        importManager.parse(uri).fold(
            onSuccess = { entries ->
                val count = cycleRepo.importCycles(entries)
                _importEvent.emit(ImportEvent.Done(count))
            },
            onFailure = { _importEvent.emit(ImportEvent.Error(it.message ?: "Import failed")) }
        )
    }

    fun updateGoal(goal: UserGoal) = viewModelScope.launch {
        prefsRepo.setGoal(goal)
    }

    fun toggleCondition(condition: Condition) = viewModelScope.launch {
        val current = prefsRepo.preferences.first().conditions.toMutableSet()
        if (condition in current) current.remove(condition) else current.add(condition)
        prefsRepo.setConditions(current)
    }

    fun deleteAllData() = viewModelScope.launch {
        cycleRepo.deleteAllData()
    }

    fun exportCsv() = viewModelScope.launch {
        runCatching {
            exportManager.exportCsv(
                logs = cycleRepo.recentLogs.first(),
                cycles = cycleRepo.cycleHistory.first()
            )
        }.fold(
            onSuccess = { _exportEvent.emit(ExportEvent.Ready(it, "text/csv")) },
            onFailure = { _exportEvent.emit(ExportEvent.Error(it.message ?: "Export failed")) }
        )
    }

    fun exportPdf() = viewModelScope.launch {
        runCatching {
            exportManager.exportPdf(
                logs = cycleRepo.recentLogs.first(),
                cycles = cycleRepo.cycleHistory.first()
            )
        }.fold(
            onSuccess = { _exportEvent.emit(ExportEvent.Ready(it, "application/pdf")) },
            onFailure = { _exportEvent.emit(ExportEvent.Error(it.message ?: "Export failed")) }
        )
    }
}
