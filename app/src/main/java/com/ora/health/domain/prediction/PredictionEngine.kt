package com.ora.health.domain.prediction

import com.ora.health.data.model.CycleEntry
import com.ora.health.domain.model.Confidence
import com.ora.health.domain.model.CyclePhase
import com.ora.health.domain.model.PredictionResult
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Singleton
class PredictionEngine @Inject constructor() {

    /**
     * Derives the next period prediction from cycle history.
     *
     * Weights recent cycles more heavily so sudden pattern shifts (new birth control,
     * illness) are picked up faster. Confidence is derived from variability so that
     * women with irregular or PCOS-affected cycles see an honest range, not a false date.
     */
    fun predict(history: List<CycleEntry>): PredictionResult {
        val sorted = history.sortedBy { it.startDate }
        if (sorted.size < 2) {
            return PredictionResult.InsufficientData(
                minimumCyclesNeeded = 2,
                cyclesLogged = sorted.size
            )
        }

        // Days between consecutive period starts — filter physiologically implausible values
        // and drop any span touching a user-excluded cycle (sick / travel / stress month).
        val lengths = sorted.zipWithNext { a, b ->
            if (a.excludedFromPredictions || b.excludedFromPredictions) null
            else ChronoUnit.DAYS.between(a.startDate, b.startDate).toInt()
        }.filterNotNull().filter { it in 15..60 }

        if (lengths.isEmpty()) {
            return PredictionResult.InsufficientData(2, sorted.size)
        }

        val mean = lengths.average()
        val stdDev = if (lengths.size > 1) {
            sqrt(lengths.sumOf { (it - mean).pow(2) } / lengths.size)
        } else 4.0

        // Recency-weighted mean so recent pattern shifts are captured
        val weightedMean = weightedAverage(lengths)

        val confidence = when {
            lengths.size < 3 || stdDev > 6.0 -> Confidence.LOW
            stdDev < 2.0 -> Confidence.HIGH
            else -> Confidence.MEDIUM
        }

        val lastStart = sorted.last().startDate
        val predictedStart = lastStart.plusDays(weightedMean.roundToInt().toLong())

        // Wider range → lower confidence; this is honest-by-design
        val halfRange = when (confidence) {
            Confidence.HIGH -> 1L
            Confidence.MEDIUM -> 3L
            Confidence.LOW -> 6L
        }

        return PredictionResult.Available(
            predictedStart = predictedStart,
            rangeStart = predictedStart.minusDays(halfRange),
            rangeEnd = predictedStart.plusDays(halfRange),
            confidence = confidence,
            averageCycleLength = weightedMean.roundToInt(),
            cycleVariability = stdDev.roundToInt(),
            basedOnCycles = lengths.size
        )
    }

    /**
     * Maps the current day-of-cycle to a phase label and description.
     * Uses the standard luteal-phase-length model (avg cycle − 14 = ovulation estimate).
     */
    fun currentPhase(lastPeriodStart: LocalDate, avgCycleLength: Int): CyclePhase {
        val today = LocalDate.now()
        val day = ChronoUnit.DAYS.between(lastPeriodStart, today).toInt() + 1
        val ovulationDay = (avgCycleLength - 14).coerceIn(10, 20)
        return when {
            day <= 0 -> CyclePhase.UNKNOWN
            day <= 5 -> CyclePhase.MENSTRUAL
            day < ovulationDay - 1 -> CyclePhase.FOLLICULAR
            day in (ovulationDay - 1)..(ovulationDay + 1) -> CyclePhase.OVULATION
            day <= avgCycleLength -> CyclePhase.LUTEAL
            else -> CyclePhase.LATE
        }
    }

    private fun weightedAverage(values: List<Int>): Double {
        if (values.isEmpty()) return 28.0
        val weights = values.indices.map { i -> (i + 1).toDouble() }
        return values.zip(weights).sumOf { (v, w) -> v * w } / weights.sum()
    }
}
