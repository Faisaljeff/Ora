package com.ora.health.domain.health

import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** One weighted component of the overall score. */
data class ScoreComponent(
    val label: String,
    val emoji: String,
    val score: Int,            // 0–100
    val note: String
)

data class CycleHealthScore(
    val total: Int,                       // 0–100
    val components: List<ScoreComponent>,
    val headline: String,                 // e.g. "Looking healthy"
    val hasEnoughData: Boolean
)

/**
 * A friendly 0–100 summary of cycle health from data we already collect. This is a wellness
 * indicator, NOT a medical score — copy stays supportive and non-alarming. Components that have
 * no data are dropped and the remaining weights are renormalised so the score stays fair.
 */
object CycleHealthScoreCalculator {

    fun compute(
        cycleLengths: List<Int>,     // recent, chronological
        recentLogs: List<DailyLog>,
    ): CycleHealthScore {
        val components = mutableListOf<Pair<ScoreComponent, Double>>()  // component to weight

        // ── Regularity (weight 0.40) ────────────────────────────────────────────
        if (cycleLengths.size >= 2) {
            val mean = cycleLengths.average()
            val sd = sqrt(cycleLengths.sumOf { (it - mean).pow(2) } / cycleLengths.size)
            val regScore = when {
                sd < 2 -> 100
                sd < 4 -> 85
                sd < 6 -> 68
                sd < 9 -> 50
                else -> 35
            }
            val note = when {
                sd < 2 -> "Very regular cycles"
                sd < 4 -> "Mostly regular — normal variation"
                sd < 6 -> "Somewhat variable"
                else -> "Quite irregular — worth understanding why"
            }
            components += ScoreComponent("Regularity", "🔄", regScore, note) to 0.40
        }

        // ── Symptom load (weight 0.25) ──────────────────────────────────────────
        val symptomLogs = recentLogs.filter { it.symptomSet().isNotEmpty() }
        if (recentLogs.isNotEmpty()) {
            // Average symptoms-per-logged-day, weighted by any severities recorded.
            val severitySum = recentLogs.sumOf { log ->
                val sev = log.severityMap()
                log.symptomSet().sumOf { (sev[it] ?: 1) }   // unrated counts as mild
            }
            val days = recentLogs.size.coerceAtLeast(1)
            val burden = severitySum.toDouble() / days       // higher = worse
            val symScore = when {
                burden < 0.5 -> 100
                burden < 1.5 -> 85
                burden < 3 -> 68
                burden < 5 -> 50
                else -> 35
            }
            val note = if (burden < 1.5) "Light symptom load" else "Symptoms are taking a toll"
            components += ScoreComponent("Symptoms", "🩹", symScore, note) to 0.25
        }

        // ── Flow (weight 0.15) ──────────────────────────────────────────────────
        val flowLogs = recentLogs.filter { it.flow != FlowIntensity.NONE }
        if (flowLogs.isNotEmpty()) {
            val heavyDays = flowLogs.count { it.flow == FlowIntensity.HEAVY }
            val floodOrClot = recentLogs.count { it.flooding || it.passedClots }
            val flowScore = when {
                heavyDays == 0 && floodOrClot == 0 -> 100
                heavyDays <= 2 && floodOrClot <= 1 -> 80
                heavyDays <= 4 -> 60
                else -> 42
            }
            val note = if (flowScore >= 80) "Flow looks typical" else "Heavier flow than ideal"
            components += ScoreComponent("Flow", "🩸", flowScore, note) to 0.15
        }

        // ── Sleep (weight 0.20) ─────────────────────────────────────────────────
        val sleeps = recentLogs.mapNotNull { it.sleepHours }.filter { it > 0 }
        if (sleeps.isNotEmpty()) {
            val avg = sleeps.average()
            val sleepScore = when {
                avg in 7.0..9.0 -> 100
                avg in 6.0..9.5 -> 82
                avg in 5.0..10.5 -> 62
                else -> 45
            }
            val note = "Averaging ${avg.roundToInt()}h sleep"
            components += ScoreComponent("Sleep", "😴", sleepScore, note) to 0.20
        }

        if (components.isEmpty()) {
            return CycleHealthScore(0, emptyList(), "Log a little more to see your score", false)
        }

        // Renormalise weights over the components we actually have.
        val totalWeight = components.sumOf { it.second }
        val total = (components.sumOf { it.first.score * it.second } / totalWeight).roundToInt()

        val headline = when {
            total >= 85 -> "Looking healthy 🌿"
            total >= 70 -> "Doing well"
            total >= 55 -> "A few things to watch"
            else -> "Worth some attention"
        }
        // "Enough data" once regularity + at least one more component are present.
        val hasReg = components.any { it.first.label == "Regularity" }
        return CycleHealthScore(total, components.map { it.first }, headline, hasReg && components.size >= 2)
    }
}
