package com.ora.health.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class FlowIntensity { NONE, SPOTTING, LIGHT, MEDIUM, HEAVY }
enum class MoodTag { HAPPY, CALM, SAD, ANXIOUS, IRRITABLE, ENERGETIC, TIRED, EMOTIONAL }
enum class CervicalMucus { DRY, STICKY, CREAMY, WATERY, EGG_WHITE }
enum class LhTestResult { NOT_TESTED, NEGATIVE, POSITIVE }

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "date")
    val date: LocalDate,

    @ColumnInfo(name = "flow")
    val flow: FlowIntensity = FlowIntensity.NONE,

    @ColumnInfo(name = "symptoms")
    val symptoms: String = "",

    /** Per-symptom severity, CSV of "Name:1|2|3" (1 mild, 2 moderate, 3 severe). Sparse — only rated ones. */
    @ColumnInfo(name = "symptom_severities")
    val symptomSeverities: String = "",

    @ColumnInfo(name = "moods")
    val moods: String = "",

    /** 1–5 scale */
    @ColumnInfo(name = "energy_level")
    val energyLevel: Int? = null,

    @ColumnInfo(name = "bbt")
    val bbt: Float? = null,

    @ColumnInfo(name = "weight_kg")
    val weightKg: Float? = null,

    @ColumnInfo(name = "sleep_hours")
    val sleepHours: Float? = null,

    @ColumnInfo(name = "cervical_mucus")
    val cervicalMucus: CervicalMucus? = null,

    @ColumnInfo(name = "lh_test")
    val lhTest: LhTestResult = LhTestResult.NOT_TESTED,

    @ColumnInfo(name = "intimacy_logged")
    val intimacyLogged: Boolean = false,

    /** 0–10 generic pain scale (endo / pelvic pain / PMDD) */
    @ColumnInfo(name = "pain_level")
    val painLevel: Int? = null,

    // ── Heavy bleeding / anemia mode ───────────────────────────────────────────
    /** Number of pads/tampons used that day — proxy for blood-loss volume */
    @ColumnInfo(name = "product_count")
    val productCount: Int? = null,
    @ColumnInfo(name = "passed_clots")
    val passedClots: Boolean = false,
    /** "", "Small", "Coin-sized", "Larger than a coin" — coarse clot-size proxy for blood loss. */
    @ColumnInfo(name = "clot_size")
    val clotSize: String = "",
    @ColumnInfo(name = "flooding")
    val flooding: Boolean = false,
    @ColumnInfo(name = "iron_taken")
    val ironTaken: Boolean = false,
    /** Occasional lab value (ng/mL) */
    @ColumnInfo(name = "ferritin")
    val ferritin: Float? = null,

    // ── Pelvic pain mode ───────────────────────────────────────────────────────
    /** Comma-separated locations (Vulva, Vaginal, Deep, Bladder, Lower back) */
    @ColumnInfo(name = "pain_locations")
    val painLocations: String = "",
    /** Comma-separated triggers (Sex, Sitting, Urination, Tampon, Exercise) */
    @ColumnInfo(name = "pain_triggers")
    val painTriggers: String = "",

    // ── Treatments (pelvic pain / perimenopause / general) ─────────────────────
    /** Comma-separated (Dilator, Pelvic-floor PT, Topical, HRT, Pain relief) */
    @ColumnInfo(name = "treatments")
    val treatments: String = "",

    // ── Perimenopause mode ─────────────────────────────────────────────────────
    @ColumnInfo(name = "hot_flash_count")
    val hotFlashCount: Int? = null,
    @ColumnInfo(name = "night_sweats")
    val nightSweats: Boolean = false,

    // ── HA recovery mode ───────────────────────────────────────────────────────
    @ColumnInfo(name = "rest_day")
    val restDay: Boolean = false,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun symptomSet(): Set<String> =
        if (symptoms.isBlank()) emptySet() else symptoms.split(",").map { it.trim() }.toSet()

    /** Map of symptom → severity (1–3). Symptoms not in the map were logged without a severity. */
    fun severityMap(): Map<String, Int> =
        if (symptomSeverities.isBlank()) emptyMap()
        else symptomSeverities.split(",").mapNotNull {
            val parts = it.split(":")
            val name = parts.getOrNull(0)?.trim()
            val level = parts.getOrNull(1)?.trim()?.toIntOrNull()
            if (name != null && level != null) name to level else null
        }.toMap()

    fun moodSet(): Set<MoodTag> =
        if (moods.isBlank()) emptySet()
        else moods.split(",").mapNotNull { runCatching { MoodTag.valueOf(it.trim()) }.getOrNull() }.toSet()

    fun painLocationSet(): Set<String> =
        if (painLocations.isBlank()) emptySet() else painLocations.split(",").map { it.trim() }.toSet()

    fun painTriggerSet(): Set<String> =
        if (painTriggers.isBlank()) emptySet() else painTriggers.split(",").map { it.trim() }.toSet()

    fun treatmentSet(): Set<String> =
        if (treatments.isBlank()) emptySet() else treatments.split(",").map { it.trim() }.toSet()
}

object CommonSymptoms {
    val list = listOf(
        // Physical
        "Cramps", "Headache", "Migraine", "Bloating", "Breast tenderness",
        "Acne", "Back pain", "Nausea", "Dizziness", "Fatigue",
        "Digestive issues", "Joint pain", "Hair loss",
        // Mental / mood
        "Mood swings", "Anxiety", "Depression", "Irritability", "Stress", "Brain fog",
        // Energy / drive
        "Low energy", "Low motivation", "Low libido", "High libido",
        // Bleeding-related
        "Spotting", "Hot flashes", "Insomnia"
    )
}
