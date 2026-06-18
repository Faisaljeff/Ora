package com.ora.health.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.DailyLog
import com.ora.health.data.repository.CycleRepository
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.ConditionModes
import com.ora.health.domain.model.PredictionResult
import com.ora.health.domain.prediction.PredictionEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class SymptomFreq(val name: String, val count: Int)

/** Condition-specific summary stat (e.g. "Iron taken: 12 days", "Hot flashes: 34"). */
data class ModeStat(val label: String, val value: String)

data class InsightsUiState(
    val prediction: PredictionResult? = null,
    val recentCycleLengths: List<Int> = emptyList(),
    val symptomFrequencies: List<SymptomFreq> = emptyList(),
    val modeStats: List<ModeStat> = emptyList(),
    val learnArticles: List<Pair<String, String>> = emptyList(),
    val totalLogged: Int = 0
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    repository: CycleRepository,
    prefsRepo: UserPreferencesRepository,
    private val predictionEngine: PredictionEngine
) : ViewModel() {

    val uiState = combine(
        repository.cycleHistory,
        repository.recentLogs,
        prefsRepo.preferences
    ) { history, logs, prefs ->
        InsightsUiState(
            prediction = predictionEngine.predict(history),
            recentCycleLengths = computeCycleLengths(history).takeLast(6),
            symptomFrequencies = computeSymptomFrequency(logs),
            modeStats = computeModeStats(logs, prefs.conditions),
            learnArticles = ConditionModes.learnArticles(prefs.conditions) + DEFAULT_ARTICLES,
            totalLogged = logs.count { it.symptoms.isNotBlank() || it.flow.name != "NONE" }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState())

    private fun computeCycleLengths(history: List<CycleEntry>): List<Int> =
        history.sortedBy { it.startDate }
            .zipWithNext { a, b -> ChronoUnit.DAYS.between(a.startDate, b.startDate).toInt() }
            .filter { it in 15..60 }

    private fun computeSymptomFrequency(logs: List<DailyLog>): List<SymptomFreq> {
        val counts = mutableMapOf<String, Int>()
        logs.forEach { log -> log.symptomSet().forEach { counts[it] = (counts[it] ?: 0) + 1 } }
        return counts.entries.sortedByDescending { it.value }.take(8).map { SymptomFreq(it.key, it.value) }
    }

    /** Per-mode rollups over the recent log window. */
    private fun computeModeStats(logs: List<DailyLog>, conditions: Set<Condition>): List<ModeStat> = buildList {
        if (ConditionModes.showHeavyBleeding(conditions)) {
            val products = logs.mapNotNull { it.productCount }.sum()
            val ironDays = logs.count { it.ironTaken }
            val floodDays = logs.count { it.flooding }
            if (products > 0) add(ModeStat("Products used (recent)", "$products"))
            add(ModeStat("Days iron taken", "$ironDays"))
            if (floodDays > 0) add(ModeStat("Flooding days", "$floodDays"))
        }
        if (ConditionModes.showPerimenopause(conditions)) {
            val flashes = logs.mapNotNull { it.hotFlashCount }.sum()
            val sweatDays = logs.count { it.nightSweats }
            add(ModeStat("Hot flashes (recent)", "$flashes"))
            add(ModeStat("Night-sweat days", "$sweatDays"))
        }
        if (ConditionModes.showPelvicPain(conditions)) {
            val painDays = logs.count { (it.painLevel ?: 0) > 0 }
            val avgPain = logs.mapNotNull { it.painLevel }.takeIf { it.isNotEmpty() }?.average()
            add(ModeStat("Days with pain", "$painDays"))
            if (avgPain != null) add(ModeStat("Avg pain level", "${"%.1f".format(avgPain)}/10"))
        }
        if (ConditionModes.showRecovery(conditions)) {
            val restDays = logs.count { it.restDay }
            val mucusDays = logs.count { it.cervicalMucus != null }
            add(ModeStat("Rest days logged", "$restDays"))
            add(ModeStat("Recovery signals (mucus)", "$mucusDays"))
        }
    }

    companion object {
        private val DEFAULT_ARTICLES = listOf(
            "What is the luteal phase?" to
                "The 10–16 days after ovulation when progesterone rises — bloating, mood shifts, and cravings are common.",
            "Irregular cycles: what's normal?" to
                "Cycles of 21–35 days are within the typical range. Consistency matters more than hitting '28 days'.",
            "Tracking basal body temperature" to
                "Your resting temperature rises ~0.2°C after ovulation. Measure at the same time, before getting up."
        )
    }
}
