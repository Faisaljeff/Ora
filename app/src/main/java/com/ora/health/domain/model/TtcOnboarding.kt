package com.ora.health.domain.model

/** Answers collected by the "Ora TTC Onboarding V1" flow (`ui/onboarding`). */

enum class PregnancyTimeline(val label: String) {
    ASAP("As soon as possible"),
    WITHIN_6_MONTHS("Within 6 months"),
    WITHIN_1_YEAR("Within 1 year"),
    JUST_LEARNING("Just learning for now")
}

enum class TryingDuration(val label: String) {
    JUST_STARTED("Just started"),
    LESS_THAN_3_MONTHS("Less than 3 months"),
    THREE_TO_SIX_MONTHS("3–6 months"),
    SIX_TO_TWELVE_MONTHS("6–12 months"),
    MORE_THAN_A_YEAR("More than a year"),
    PREFER_NOT_TO_SAY("Prefer not to say")
}

enum class CycleRegularity(val label: String) {
    VERY_REGULAR("Very regular"),
    MOSTLY_REGULAR("Mostly regular"),
    SOMETIMES_IRREGULAR("Sometimes irregular"),
    VERY_IRREGULAR("Very irregular"),
    NOT_SURE("I'm not sure")
}

enum class FertilityConfidence(val label: String) {
    VERY_CONFIDENT("Very confident"),
    SOMEWHAT_CONFIDENT("Somewhat confident"),
    NOT_VERY_CONFIDENT("Not very confident"),
    NO_IDEA("I have no idea")
}

enum class BirthControlType(val label: String) {
    NONE("No"),
    PILL("Birth control pill"),
    HORMONAL_IUD("Hormonal IUD"),
    COPPER_IUD("Copper IUD"),
    IMPLANT("Implant"),
    INJECTION("Injection"),
    PATCH("Patch"),
    RING("Ring"),
    CONDOMS("Condoms"),
    OTHER("Other"),
    PREFER_NOT_TO_SAY("Prefer not to answer")
}

enum class PartnerSupport(val label: String) {
    YES("Yes"),
    SOMEWHAT("Somewhat"),
    NOT_RIGHT_NOW("Not right now"),
    NO_PARTNER("I don't have a partner"),
    PREFER_NOT_TO_SAY("Prefer not to answer")
}

enum class LifestyleFactor(val label: String) {
    HIGH_STRESS("High stress"),
    POOR_SLEEP("Poor sleep"),
    SHIFT_WORK("Shift work"),
    FREQUENT_TRAVEL("Frequent travel"),
    EXERCISES_REGULARLY("Exercise regularly"),
    HEALTHY_DIET("Healthy diet"),
    NONE("None of these")
}

enum class PersonalizationPriority(val label: String) {
    PREDICT_FERTILE_DAYS("Predict fertile days"),
    TRACK_OVULATION("Track ovulation"),
    UNDERSTAND_SYMPTOMS("Understand symptoms"),
    PREPARE_FOR_PREGNANCY("Prepare for pregnancy"),
    LEARN_FROM_EXPERTS("Learn from experts"),
    DAILY_GUIDANCE("Get daily guidance"),
    UNDERSTAND_PATTERNS("Understand cycle patterns"),
    FEEL_IN_CONTROL("Feel more in control")
}

/** The "secret sauce" screen — Flo doesn't ask this. Drives notification/content tone. */
enum class SupportPreference(val emoji: String, val label: String) {
    ARTICLES("📚", "Learn through articles"),
    QUICK_TIPS("🎯", "Quick daily tips"),
    GUIDED_PLANS("📅", "Guided plans"),
    COMMUNITY("💬", "Community discussions"),
    GENTLE_REMINDERS("🔔", "Gentle reminders")
}

/** Onboarding-only symptom checklist (lighter than the full in-app `CommonSymptoms` list). */
object OnboardingSymptoms {
    val list = listOf(
        "Irregular periods", "Painful periods", "Spotting", "Acne",
        "Mood changes", "Fatigue", "Bloating", "Headaches"
    )
}
