package com.ora.health.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import com.ora.health.data.repository.CycleRepository
import com.ora.health.domain.model.PredictionResult
import com.ora.health.domain.prediction.PredictionEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    /** All days that had period flow logged or fall within a logged cycle entry */
    val periodDays: Set<LocalDate> = emptySet(),
    /** First day of each logged cycle (shown with a dot indicator) */
    val cycleStartDays: Set<LocalDate> = emptySet(),
    /** Predicted start window for the next period */
    val predictedWindow: Pair<LocalDate, LocalDate>? = null,
    /** Estimated fertile window for the current cycle (shown if goal = TTC/AVOID) */
    val fertileWindow: Pair<LocalDate, LocalDate>? = null,
    /** Days that had any logged data (symptoms, mood, BBT etc.) */
    val loggedDays: Set<LocalDate> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CycleRepository,
    private val predictionEngine: PredictionEngine
) : ViewModel() {

    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    val displayedMonth: StateFlow<YearMonth> = _displayedMonth.asStateFlow()

    val uiState: StateFlow<CalendarUiState> = _displayedMonth.flatMapLatest { month ->
        combine(
            repository.cycleHistory,
            repository.observeLogsInRange(month.atDay(1), month.atEndOfMonth())
        ) { history, logs ->
            buildState(month, history, logs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun nextMonth() { _displayedMonth.value = _displayedMonth.value.plusMonths(1) }
    fun prevMonth() { _displayedMonth.value = _displayedMonth.value.minusMonths(1) }

    private fun buildState(
        month: YearMonth,
        history: List<CycleEntry>,
        logs: List<DailyLog>
    ): CalendarUiState {
        // Period days from logged flow intensity
        val flowLoggedDays = logs.filter { it.flow != FlowIntensity.NONE }.map { it.date }.toSet()

        // Period days inferred from cycle entry start/end ranges (fills in days between)
        val inferredPeriodDays = history.flatMap { entry ->
            val end = entry.endDate ?: entry.startDate.plusDays(4)
            dateRange(entry.startDate, end).filter { YearMonth.from(it) == month }
        }.toSet()

        val prediction = predictionEngine.predict(history)
        val lastPeriodStart = history.maxByOrNull { it.startDate }?.startDate
        val avgLength = (prediction as? PredictionResult.Available)?.averageCycleLength ?: 28

        // Predicted window for the next period (only show if in this month or future)
        val predictedWindow = (prediction as? PredictionResult.Available)?.let {
            it.rangeStart to it.rangeEnd
        }

        // Fertile window: 5 days before estimated ovulation in the current cycle
        val fertileWindow = lastPeriodStart?.let { start ->
            val ovulationDay = start.plusDays((avgLength - 14).toLong())
            ovulationDay.minusDays(5) to ovulationDay.plusDays(1)
        }

        return CalendarUiState(
            displayedMonth = month,
            periodDays = flowLoggedDays + inferredPeriodDays,
            cycleStartDays = history.map { it.startDate }.toSet(),
            predictedWindow = predictedWindow,
            fertileWindow = fertileWindow,
            loggedDays = logs.map { it.date }.toSet()
        )
    }

    private fun dateRange(start: LocalDate, end: LocalDate): List<LocalDate> {
        val result = mutableListOf<LocalDate>()
        var current = start
        while (!current.isAfter(end)) {
            result.add(current)
            current = current.plusDays(1)
        }
        return result
    }
}
