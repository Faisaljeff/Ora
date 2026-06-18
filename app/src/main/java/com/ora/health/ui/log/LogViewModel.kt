package com.ora.health.ui.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import com.ora.health.data.repository.CycleRepository
import com.ora.health.data.repository.UserPreferences
import com.ora.health.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogViewModel @Inject constructor(
    private val repository: CycleRepository,
    prefsRepo: UserPreferencesRepository
) : ViewModel() {

    /** Exposes goal + conditions so LogBottomSheet can adapt its fields. */
    val userPrefs = prefsRepo.preferences.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserPreferences()
    )

    /** Returns the saved log for a date (used to pre-fill the sheet when editing). */
    suspend fun logFor(date: java.time.LocalDate): DailyLog? = repository.logForDate(date)

    /**
     * Persists a fully-assembled draft for the draft's date (today or a past day).
     * Reuses the existing row id for that date so re-saving edits the entry
     * instead of inserting a duplicate.
     */
    fun saveLog(draft: DailyLog) = viewModelScope.launch {
        val existingId = repository.logForDate(draft.date)?.id ?: 0L
        repository.upsertLog(draft.copy(id = existingId))
        if (draft.flow != FlowIntensity.NONE) {
            // Start a new cycle only if this bleeding day isn't already part of
            // the most recent period — otherwise editing a log would corrupt history.
            val last = repository.cycleHistory.first().maxByOrNull { it.startDate }
            val withinCurrentPeriod = last != null &&
                !draft.date.isBefore(last.startDate) &&
                java.time.temporal.ChronoUnit.DAYS.between(last.startDate, draft.date) <= 9
            if (!withinCurrentPeriod) repository.startPeriod(draft.date)
        }
    }
}
