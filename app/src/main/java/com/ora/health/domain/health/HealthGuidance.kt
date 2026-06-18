package com.ora.health.domain.health

import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * A single, gently-worded observation the user might want to raise with a clinician.
 * Severity orders how prominently it's shown; [title] is the pattern, [body] explains it
 * without diagnosing, [discuss] is the suggested action.
 */
data class GuidanceItem(
    val emoji: String,
    val title: String,
    val body: String,
    val discuss: String
)

/**
 * Surfaces *patterns worth discussing with a doctor* — explicitly NOT a diagnosis. Every item is
 * phrased as "this pattern can be associated with… worth raising," never "you have X." This is the
 * "medical insight" users say is missing, delivered safely.
 */
object HealthGuidance {

    fun analyze(cycleLengths: List<Int>, recentLogs: List<DailyLog>): List<GuidanceItem> {
        val items = mutableListOf<GuidanceItem>()

        // ── Very irregular cycles ───────────────────────────────────────────────
        if (cycleLengths.size >= 3) {
            val mean = cycleLengths.average()
            val sd = sqrt(cycleLengths.sumOf { (it - mean).pow(2) } / cycleLengths.size)
            val anyLong = cycleLengths.any { it > 35 }
            if (sd >= 7 || anyLong) {
                items += GuidanceItem(
                    "🔄", "Your cycles vary a lot",
                    "Cycles that swing widely or run long can be natural — or linked to things like PCOS, thyroid changes or stress.",
                    "Bring your cycle history to a GP or gynaecologist if this is new or bothering you."
                )
            }
        }

        // ── Heavy bleeding + iron ────────────────────────────────────────────────
        val heavyDays = recentLogs.count { it.flow == FlowIntensity.HEAVY }
        val floodOrClot = recentLogs.count { it.flooding || it.passedClots }
        if (heavyDays >= 3 || floodOrClot >= 2) {
            items += GuidanceItem(
                "🩸", "Heavy bleeding showing up",
                "Frequent heavy days, flooding or coin-sized clots can drain iron and are worth quantifying.",
                "Ask about a ferritin (iron) blood test, and mention fibroids if there's pelvic pressure."
            )
        }

        // ── Painful sex / pelvic pain ────────────────────────────────────────────
        val painfulSex = recentLogs.count { "Sex" in it.painTriggerSet() }
        val highPainDays = recentLogs.count { (it.painLevel ?: 0) >= 7 }
        if (painfulSex >= 2 || highPainDays >= 3) {
            items += GuidanceItem(
                "⚡", "Significant pain pattern",
                "Recurring severe pain — especially with sex — is common but not something you should just put up with. It can relate to endometriosis or pelvic-floor issues.",
                "A pain diary (which you now have) is exactly what a specialist needs. Consider raising it."
            )
        }

        // ── Severe luteal mood (PMDD-style) ──────────────────────────────────────
        val moodHeavy = recentLogs.count { log ->
            val s = log.symptomSet()
            ("Depression" in s || "Hopelessness" in s || "Rage" in s || "Anxiety" in s) &&
                (log.severityMap().values.any { it >= 3 } || "Hopelessness" in s || "Rage" in s)
        }
        if (moodHeavy >= 3) {
            items += GuidanceItem(
                "🌧️", "Strong mood symptoms",
                "Severe mood symptoms that cluster before your period can point to PMDD, which is very treatable.",
                "Two cycles of daily mood tracking is the standard tool for diagnosis — keep logging and share it."
            )
        }

        // ── Frequent migraines ───────────────────────────────────────────────────
        val migraineDays = recentLogs.count { "Migraine" in it.symptomSet() }
        if (migraineDays >= 3) {
            items += GuidanceItem(
                "🤯", "Migraines recurring",
                "Migraines that track with your cycle (menstrual migraine) have specific treatments — and matter for birth-control choice.",
                "Worth mentioning to a doctor, especially before starting estrogen-containing contraception."
            )
        }

        return items
    }
}
