package com.ora.health.domain.model

/**
 * A user's current life stage. Anything other than [CYCLING] pauses predictions and
 * period reminders — without ever deleting logged data — so the app never, e.g., keeps
 * sending "period soon" notifications after a pregnancy loss (a top complaint in reviews).
 */
enum class LifeState(
    val label: String,
    val emoji: String,
    /** Short, careful description shown when choosing this state. */
    val blurb: String,
    /** Banner copy shown on the Today screen while this state is active. */
    val banner: String
) {
    CYCLING(
        label = "Tracking my cycle",
        emoji = "🌙",
        blurb = "Normal cycle tracking with predictions and reminders.",
        banner = ""
    ),
    PREGNANT(
        label = "Pregnant",
        emoji = "🤰",
        blurb = "Pauses period predictions and reminders. Your history is kept safe.",
        banner = "Cycle predictions are paused while you're pregnant. Your data is safe — resume anytime."
    ),
    POSTPARTUM(
        label = "Postpartum",
        emoji = "🍼",
        blurb = "Cycles can take a while to return, especially while nursing. No pressure, no false predictions.",
        banner = "You're in postpartum mode. Cycles can be irregular for a while — Ora won't guess until you're ready."
    ),
    LOSS(
        label = "After a loss",
        emoji = "🤍",
        blurb = "Pauses everything gently. Take all the time you need. Nothing is deleted.",
        banner = "Predictions and reminders are paused. We're so sorry. Resume whenever — only when you're ready."
    ),
    PAUSED(
        label = "Just pause for now",
        emoji = "⏸️",
        blurb = "Stops predictions and reminders without deleting anything. Resume in one tap.",
        banner = "Tracking is paused. Your data is safe — resume whenever you like."
    );

    val pausesCycle: Boolean get() = this != CYCLING
}
