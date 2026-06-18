package com.ora.health.ui.today

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.export.ExportManager
import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.DailyLog
import com.ora.health.data.repository.CycleRepository
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.domain.model.CyclePhase
import com.ora.health.domain.model.LifeState
import com.ora.health.domain.model.PredictionResult
import com.ora.health.domain.model.UserGoal
import com.ora.health.domain.health.CycleHealthScore
import com.ora.health.domain.health.CycleHealthScoreCalculator
import com.ora.health.domain.health.GuidanceItem
import com.ora.health.domain.health.HealthGuidance
import com.ora.health.domain.prediction.PredictionEngine
import com.ora.health.notification.ReminderScheduler
import com.ora.health.ui.settings.ExportEvent
import androidx.glance.appwidget.updateAll
import com.ora.health.widget.OraWidget
import com.ora.health.widget.WidgetSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class TodayUiState(
    val prediction: PredictionResult? = null,
    val currentPhase: CyclePhase = CyclePhase.UNKNOWN,
    val cycleDay: Int? = null,
    val isPeriodOngoing: Boolean = false,
    val todayLog: DailyLog? = null,
    val goal: UserGoal = UserGoal.UNDERSTAND_BODY,
    val recentCycleLengths: List<Int> = emptyList(),
    val cycleHistory: List<CycleEntry> = emptyList(),   // newest first
    val intimacyDates: List<LocalDate> = emptyList(),   // newest first
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "09:00",
    val lifeState: LifeState = LifeState.CYCLING,
    val birthControlMode: Boolean = false,
    val teenMode: Boolean = false,
    val syncEnabled: Boolean = false,
    val discreetNotifications: Boolean = false,
    val healthScore: CycleHealthScore? = null,
    val guidance: List<GuidanceItem> = emptyList(),
    val dashboardWelcomeDismissed: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val predictionEngine: PredictionEngine,
    private val reminderScheduler: ReminderScheduler,
    private val prefsRepo: UserPreferencesRepository,
    private val exportManager: ExportManager,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _exportEvent = MutableSharedFlow<ExportEvent>()
    val exportEvent: SharedFlow<ExportEvent> = _exportEvent.asSharedFlow()

    val uiState = combine(
        repository.cycleHistory,
        repository.observeTodayLog(),
        prefsRepo.preferences,
        repository.recentLogs
    ) { history, todayLog, prefs, logs ->
        val prediction = predictionEngine.predict(history)
        val lastPeriod = history.maxByOrNull { it.startDate }
        val avgLength = (prediction as? PredictionResult.Available)?.averageCycleLength ?: 28

        val phase = lastPeriod?.let {
            predictionEngine.currentPhase(it.startDate, avgLength)
        } ?: CyclePhase.UNKNOWN

        val cycleDay = lastPeriod?.let {
            ChronoUnit.DAYS.between(it.startDate, LocalDate.now()).toInt() + 1
        }

        val isPeriodOngoing = lastPeriod?.endDate == null && phase == CyclePhase.MENSTRUAL

        val cycleLengths = computeCycleLengths(history)
        val healthScore = CycleHealthScoreCalculator.compute(cycleLengths, logs)
        val guidance = HealthGuidance.analyze(cycleLengths, logs)

        // Reminders pause entirely during pregnancy / postpartum / loss / manual pause.
        val periodRemindersOn = prefs.reminderEnabled && !prefs.lifeState.pausesCycle
        reminderScheduler.reschedule(prediction, periodRemindersOn, prefs.discreetNotifications)
        // Daily pill reminder only when on birth control with the reminder enabled.
        reminderScheduler.schedulePillReminder(
            enabled = prefs.birthControlMode && prefs.pillReminderEnabled,
            time = prefs.pillReminderTime,
            discreet = prefs.discreetNotifications
        )
        // Ovulation reminder — only when fertility surfaces apply.
        reminderScheduler.scheduleOvulationReminder(
            prediction,
            enabled = prefs.ovulationReminderEnabled && !prefs.lifeState.pausesCycle &&
                !prefs.birthControlMode && !prefs.teenMode,
            discreet = prefs.discreetNotifications
        )
        reminderScheduler.scheduleWaterReminder(prefs.waterReminderEnabled, prefs.discreetNotifications)
        reminderScheduler.scheduleDoctorReminder(
            prefs.doctorAppointmentAt, prefs.doctorAppointmentLabel, prefs.discreetNotifications
        )

        TodayUiState(
            prediction = prediction,
            currentPhase = phase,
            cycleDay = cycleDay,
            isPeriodOngoing = isPeriodOngoing,
            todayLog = todayLog,
            goal = prefs.goal,
            recentCycleLengths = cycleLengths,
            cycleHistory = history.sortedByDescending { it.startDate },
            intimacyDates = logs.filter { it.intimacyLogged }.map { it.date }.sortedDescending(),
            reminderEnabled = prefs.reminderEnabled,
            reminderTime = prefs.reminderTime,
            lifeState = prefs.lifeState,
            birthControlMode = prefs.birthControlMode,
            teenMode = prefs.teenMode,
            syncEnabled = prefs.syncEnabled,
            discreetNotifications = prefs.discreetNotifications,
            healthScore = healthScore,
            guidance = guidance,
            dashboardWelcomeDismissed = prefs.dashboardWelcomeDismissed,
            isLoading = false
        )
    }.onEach { writeWidgetSnapshot(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    /** Persist a small snapshot for the home-screen widget and ask it to refresh. */
    private fun writeWidgetSnapshot(state: TodayUiState) {
        val hasData = state.currentPhase != CyclePhase.UNKNOWN && state.cycleDay != null
        WidgetSnapshot.save(
            appContext,
            WidgetSnapshot(
                hasData = hasData,
                cycleDay = state.cycleDay ?: WidgetSnapshot.NONE,
                phaseLabel = if (hasData) state.currentPhase.label else "",
                daysToPeriod = daysUntilPeriod(state.prediction) ?: WidgetSnapshot.NONE,
                paused = state.lifeState.pausesCycle,
                discreet = state.discreetNotifications
            )
        )
        viewModelScope.launch {
            runCatching { OraWidget().updateAll(appContext) }
        }
    }

    private fun computeCycleLengths(history: List<CycleEntry>): List<Int> =
        history.sortedBy { it.startDate }
            .zipWithNext { a, b -> ChronoUnit.DAYS.between(a.startDate, b.startDate).toInt() }
            .filter { it in 15..60 }
            .takeLast(6)

    fun logPeriodStart() = viewModelScope.launch {
        repository.startPeriod()
    }

    fun logPeriodEnd() = viewModelScope.launch {
        repository.endPeriod()
    }

    fun quickLogSymptom(symptom: String) = viewModelScope.launch {
        repository.addSymptomForDate(LocalDate.now(), symptom)
    }

    fun logIntimacyToday() = viewModelScope.launch {
        repository.setIntimacyForDate(LocalDate.now(), true)
    }

    fun correctPrediction(actualDate: LocalDate, reason: String?) = viewModelScope.launch {
        repository.correctPrediction(actualDate, reason)
    }

    fun toggleReminder(enabled: Boolean) = viewModelScope.launch {
        val prefs = prefsRepo.preferences.first()
        prefsRepo.setReminder(enabled, prefs.reminderTime)
        val prediction = predictionEngine.predict(repository.cycleHistory.first())
        reminderScheduler.reschedule(
            prediction, enabled && !prefs.lifeState.pausesCycle, prefs.discreetNotifications
        )
    }

    fun setCycleExcluded(id: Long, excluded: Boolean, reason: String?) = viewModelScope.launch {
        repository.setCycleExcluded(id, excluded, reason)
    }

    fun resumeCycling() = viewModelScope.launch {
        prefsRepo.setLifeState(LifeState.CYCLING)
    }

    fun exportCsv() = viewModelScope.launch {
        runCatching {
            exportManager.exportCsv(
                logs = repository.recentLogs.first(),
                cycles = repository.cycleHistory.first()
            )
        }.fold(
            onSuccess = { _exportEvent.emit(ExportEvent.Ready(it, "text/csv")) },
            onFailure = { _exportEvent.emit(ExportEvent.Error(it.message ?: "Export failed")) }
        )
    }

    fun dismissWelcomeCard() = viewModelScope.launch {
        prefsRepo.setDashboardWelcomeDismissed()
    }

    fun exportPdf() = viewModelScope.launch {
        runCatching {
            exportManager.exportPdf(
                logs = repository.recentLogs.first(),
                cycles = repository.cycleHistory.first()
            )
        }.fold(
            onSuccess = { _exportEvent.emit(ExportEvent.Ready(it, "application/pdf")) },
            onFailure = { _exportEvent.emit(ExportEvent.Error(it.message ?: "Export failed")) }
        )
    }
}
