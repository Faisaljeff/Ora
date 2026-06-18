package com.ora.health.domain.model

import java.time.LocalDate

enum class Confidence {
    HIGH,    // stdDev < 2 days  — reliable
    MEDIUM,  // stdDev 2–4.5 days — normal variation
    LOW      // stdDev > 4.5 days — irregular cycle
}

sealed class PredictionResult {

    data class Available(
        val predictedStart: LocalDate,
        val rangeStart: LocalDate,
        val rangeEnd: LocalDate,
        val confidence: Confidence,
        val averageCycleLength: Int,
        val cycleVariability: Int,
        val basedOnCycles: Int
    ) : PredictionResult()

    data class InsufficientData(
        val minimumCyclesNeeded: Int,
        val cyclesLogged: Int
    ) : PredictionResult()
}
