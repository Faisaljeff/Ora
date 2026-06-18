package com.ora.health.widget

import android.content.Context

/**
 * A tiny, on-device snapshot the home-screen widget reads. Written by the app whenever Today
 * recomputes. Lives in app-private SharedPreferences (same protection as the rest of prefs) so
 * the widget can render without opening the encrypted database in a background process.
 */
data class WidgetSnapshot(
    val hasData: Boolean,
    val cycleDay: Int,
    val phaseLabel: String,
    val daysToPeriod: Int,   // Int.MIN_VALUE when unknown
    val paused: Boolean,
    val discreet: Boolean
) {
    companion object {
        private const val PREFS = "ora_widget"
        private const val K_HAS = "has_data"
        private const val K_DAY = "cycle_day"
        private const val K_PHASE = "phase_label"
        private const val K_DAYS = "days_to_period"
        private const val K_PAUSED = "paused"
        private const val K_DISCREET = "discreet"
        const val NONE = Int.MIN_VALUE

        fun save(context: Context, snapshot: WidgetSnapshot) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().apply {
                putBoolean(K_HAS, snapshot.hasData)
                putInt(K_DAY, snapshot.cycleDay)
                putString(K_PHASE, snapshot.phaseLabel)
                putInt(K_DAYS, snapshot.daysToPeriod)
                putBoolean(K_PAUSED, snapshot.paused)
                putBoolean(K_DISCREET, snapshot.discreet)
                apply()
            }
        }

        fun read(context: Context): WidgetSnapshot {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return WidgetSnapshot(
                hasData = p.getBoolean(K_HAS, false),
                cycleDay = p.getInt(K_DAY, NONE),
                phaseLabel = p.getString(K_PHASE, "") ?: "",
                daysToPeriod = p.getInt(K_DAYS, NONE),
                paused = p.getBoolean(K_PAUSED, false),
                discreet = p.getBoolean(K_DISCREET, false)
            )
        }
    }
}
