package com.ora.health.domain.model

enum class UserGoal(val emoji: String, val label: String, val description: String) {
    UNDERSTAND_BODY(
        emoji = "🌸",
        label = "Understand my cycle",
        description = "Track your cycle, symptoms, and patterns."
    ),
    TTC(
        emoji = "🤰",
        label = "Trying for pregnancy",
        description = "Optimise timing with fertile window and ovulation tracking."
    ),
    PREGNANCY_TRACKING(
        emoji = "🍼",
        label = "Track my pregnancy",
        description = "Week-by-week tracking through your pregnancy."
    ),
    REPRODUCTIVE_HEALTH(
        emoji = "💖",
        label = "Improve reproductive health",
        description = "PCOS, endometriosis, PMDD, heavy bleeding, pelvic pain, and more."
    ),
    INTIMACY(
        emoji = "🔥",
        label = "Improve intimacy",
        description = "Understand how your cycle affects desire and connection."
    ),
    LEARN_BODY(
        emoji = "🌿",
        label = "Learn more about my body",
        description = "Cycle education, at your own pace."
    ),
    AVOID_PREGNANCY(
        emoji = "🛡️",
        label = "Avoid pregnancy",
        description = "Track fertile windows and cycle patterns."
    )
}

/**
 * Conditions Ora can tailor tracking for. The first five are dedicated "modes" with
 * bespoke logging fields + content; the remainder add lighter symptom tailoring.
 */
enum class Condition(val label: String, val blurb: String) {
    // ── Dedicated modes ───────────────────────────────────────────────────────
    HEAVY_BLEEDING(
        "Heavy bleeding / anemia",
        "Quantify blood loss, track iron, and watch for anemia symptoms."
    ),
    PELVIC_PAIN(
        "Pelvic pain / painful sex",
        "Map pain, log triggers, and track what treatments help. Fully private."
    ),
    HYPOTHALAMIC_AMENORRHEA(
        "Period recovery (HA)",
        "Gentle, non-obsessive tracking of recovery signals to get your cycle back."
    ),
    PMDD(
        "PMDD",
        "Daily mood + symptom rating across your cycle to spot the luteal pattern."
    ),
    PERIMENOPAUSE(
        "Perimenopause / menopause",
        "Hot flashes, sleep, mood, and HRT — through the transition and beyond."
    ),
    // ── Lighter tailoring ─────────────────────────────────────────────────────
    PCOS("PCOS", "Surfaces acne, hair, and irregular-cycle tracking."),
    ENDOMETRIOSIS("Endometriosis", "Adds detailed pain tracking through your cycle."),
    IRREGULAR_CYCLES("Irregular cycles", "Wider, honest prediction ranges."),
    FIBROIDS("Uterine fibroids", "Heavy-bleeding and pressure-symptom tracking."),
    OTHER("Other", "General symptom tracking.")
}

enum class LanguageStyle { STANDARD, GENDER_NEUTRAL }

enum class AppTheme { CALM, DUSK, SAGE, SLATE }
