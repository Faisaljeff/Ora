package com.ora.health.domain.model

/**
 * Single source of truth for how each condition tailors the experience:
 * extra symptom chips, which bespoke log sections to show, and supportive content.
 *
 * Keeping this here means LogBottomSheet, Today, and Insights all stay consistent.
 */
object ConditionModes {

    /** Extra symptom chips added to the daily log when a condition is active. */
    fun extraSymptoms(conditions: Set<Condition>): List<String> = buildList {
        if (Condition.PCOS in conditions)
            addAll(listOf("Acne flare", "Hair loss", "Excess hair growth", "Sugar cravings"))
        if (Condition.PERIMENOPAUSE in conditions)
            addAll(listOf("Hot flashes", "Night sweats", "Vaginal dryness", "Brain fog", "Joint aches"))
        if (Condition.PMDD in conditions)
            addAll(listOf("Hopelessness", "Rage", "Overwhelm", "Tearfulness", "Social withdrawal"))
        if (Condition.HYPOTHALAMIC_AMENORRHEA in conditions)
            addAll(listOf("Cold hands/feet", "Low libido", "Increased hunger"))
    }.distinct()

    // ── Which bespoke sections to render in the log sheet ───────────────────────
    fun showHeavyBleeding(c: Set<Condition>) =
        Condition.HEAVY_BLEEDING in c || Condition.FIBROIDS in c
    fun showPelvicPain(c: Set<Condition>) =
        Condition.PELVIC_PAIN in c || Condition.ENDOMETRIOSIS in c
    fun showPainSlider(c: Set<Condition>) =
        Condition.PELVIC_PAIN in c || Condition.ENDOMETRIOSIS in c || Condition.PMDD in c
    fun showPerimenopause(c: Set<Condition>) = Condition.PERIMENOPAUSE in c
    fun showRecovery(c: Set<Condition>) = Condition.HYPOTHALAMIC_AMENORRHEA in c
    fun showHrtTreatment(c: Set<Condition>) = Condition.PERIMENOPAUSE in c

    val PAIN_LOCATIONS = listOf("Vulva", "Vaginal", "Deep / internal", "Bladder", "Lower back", "Abdomen")
    val PAIN_TRIGGERS = listOf("Sex", "Sitting", "Urination", "Tampon / exam", "Exercise", "Spontaneous")

    fun treatmentOptions(c: Set<Condition>): List<String> = buildList {
        if (showPelvicPain(c)) addAll(listOf("Dilator", "Pelvic-floor PT", "Topical", "Pain relief", "Heat"))
        if (showPerimenopause(c)) addAll(listOf("HRT", "Vaginal estrogen", "SSRI", "Pain relief"))
    }.distinct()

    /**
     * Supportive, non-clinical mode banner shown at the top of the log sheet.
     * For HA recovery the tone is deliberately gentle + anti-obsessive.
     */
    fun logBanner(conditions: Set<Condition>): String? = when {
        Condition.HYPOTHALAMIC_AMENORRHEA in conditions ->
            "Recovery isn't linear. Log only what feels helpful — Ora doesn't track calories or push weight goals."
        Condition.PELVIC_PAIN in conditions ->
            "This is private to your device. Track what helps, at your own pace."
        Condition.HEAVY_BLEEDING in conditions ->
            "Tracking blood loss and iron helps you and your doctor see the full picture."
        else -> null
    }

    /** Mode-specific learn content surfaced in Insights. */
    fun learnArticles(conditions: Set<Condition>): List<Pair<String, String>> = buildList {
        if (Condition.HEAVY_BLEEDING in conditions || Condition.FIBROIDS in conditions) {
            add("How much bleeding is 'too much'?" to
                "Soaking a pad/tampon hourly for several hours, clots larger than a coin, or 'flooding' are signs to discuss with a doctor.")
            add("Heavy periods & iron" to
                "Heavy bleeding is a leading cause of iron-deficiency anemia. Tracking flow + iron helps catch it early.")
        }
        if (Condition.PELVIC_PAIN in conditions) {
            add("Vulvodynia, vaginismus & dyspareunia" to
                "Different causes, often overlapping. A pain diary is one of the most useful things to bring to a specialist.")
            add("Pelvic-floor physical therapy" to
                "Evidence-based first-line treatment for many pelvic pain conditions. Tracking sessions shows what's working.")
        }
        if (Condition.HYPOTHALAMIC_AMENORRHEA in conditions) {
            add("HA recovery signs" to
                "Returning cervical mucus, a rising BBT baseline, warmer extremities, and libido are early signs — before your first bleed.")
            add("Why rest matters" to
                "Reducing training stress is often essential to recovery. Rest days are progress, not setbacks.")
        }
        if (Condition.PMDD in conditions) {
            add("PMDD vs PMS" to
                "PMDD causes severe luteal-phase mood symptoms that disrupt daily life. Two months of daily tracking aids diagnosis.")
        }
        if (Condition.PERIMENOPAUSE in conditions) {
            add("What is perimenopause?" to
                "The years of fluctuating hormones before your final period. Cycles get irregular; hot flashes and sleep changes are common.")
        }
    }
}
