package com.ora.health.domain.model

enum class CyclePhase(
    val label: String,
    val description: String
) {
    MENSTRUAL(
        label = "Menstrual",
        description = "Your period is here. Estrogen and progesterone are at their lowest — " +
                "rest, warmth, and iron-rich foods support your body now."
    ),
    FOLLICULAR(
        label = "Follicular",
        description = "Energy begins to rise as estrogen builds. Focus, creativity, and stamina " +
                "often increase in this phase."
    ),
    OVULATION(
        label = "Ovulation",
        description = "Peak estrogen triggers LH surge and egg release. Energy and confidence " +
                "tend to peak here."
    ),
    LUTEAL(
        label = "Luteal",
        description = "Progesterone rises to prepare the uterus. You may notice mood shifts, " +
                "bloating, or food cravings — all normal."
    ),
    LATE(
        label = "Late",
        description = "Your period is later than usual. Stress, illness, travel, or cycle " +
                "changes can cause this — it doesn't necessarily mean something is wrong."
    ),
    UNKNOWN(
        label = "Tracking",
        description = "Log a couple of cycles and Ora will map your phases here."
    )
}
