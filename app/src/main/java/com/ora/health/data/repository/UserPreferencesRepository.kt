package com.ora.health.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ora.health.domain.model.AppTheme
import com.ora.health.domain.model.BirthControlType
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.CycleRegularity
import com.ora.health.domain.model.FertilityConfidence
import com.ora.health.domain.model.LanguageStyle
import com.ora.health.domain.model.LifeState
import com.ora.health.domain.model.LifestyleFactor
import com.ora.health.domain.model.PartnerSupport
import com.ora.health.domain.model.PersonalizationPriority
import com.ora.health.domain.model.PregnancyTimeline
import com.ora.health.domain.model.SupportPreference
import com.ora.health.domain.model.TryingDuration
import com.ora.health.domain.model.UserGoal
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("ora_prefs")

data class UserPreferences(
    val onboardingDone: Boolean = false,
    val goal: UserGoal = UserGoal.UNDERSTAND_BODY,
    val conditions: Set<Condition> = emptySet(),
    val languageStyle: LanguageStyle = LanguageStyle.STANDARD,
    val theme: AppTheme = AppTheme.CALM,
    val appLockEnabled: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "08:00",
    val syncEnabled: Boolean = false,
    val lastSyncedAt: Long = 0L,
    // ── Review-driven additions ────────────────────────────────────────────────
    /** Notifications use neutral wording (no "period") so they're discreet on a lock screen. */
    val discreetNotifications: Boolean = false,
    /** Pregnant / postpartum / loss / paused suppress predictions + reminders without losing data. */
    val lifeState: LifeState = LifeState.CYCLING,
    /** Hormonal birth control: suppresses fertile-window/ovulation surfaces, enables a pill reminder. */
    val birthControlMode: Boolean = false,
    val pillReminderEnabled: Boolean = false,
    val pillReminderTime: String = "21:00",
    /** Gentler, education-first experience with no fertility/intimacy surfaces. */
    val teenMode: Boolean = false,
    val ovulationReminderEnabled: Boolean = false,
    val waterReminderEnabled: Boolean = false,
    /** Epoch millis of an upcoming appointment, or 0 if none. */
    val doctorAppointmentAt: Long = 0L,
    val doctorAppointmentLabel: String = "",
    // ── "Ora TTC Onboarding V1" answers (only populated when goal == TTC) ──────
    val pregnancyTimeline: PregnancyTimeline? = null,
    val tryingDuration: TryingDuration? = null,
    val cycleRegularity: CycleRegularity? = null,
    val fertilityConfidence: FertilityConfidence? = null,
    val birthControlType: BirthControlType? = null,
    val partnerSupport: PartnerSupport? = null,
    val onboardingSymptoms: Set<String> = emptySet(),
    val lifestyleFactors: Set<LifestyleFactor> = emptySet(),
    val personalizationPriorities: Set<PersonalizationPriority> = emptySet(),
    val supportPreferences: Set<SupportPreference> = emptySet(),
    /** First-dashboard "Welcome to Ora" card has been seen/dismissed. */
    val dashboardWelcomeDismissed: Boolean = false
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val ds = context.dataStore

    val preferences: Flow<UserPreferences> = ds.data.map { prefs ->
        UserPreferences(
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            goal = prefs[Keys.GOAL]?.let { runCatching { UserGoal.valueOf(it) }.getOrNull() }
                ?: UserGoal.UNDERSTAND_BODY,
            conditions = prefs[Keys.CONDITIONS]
                ?.split(",")
                ?.mapNotNull { runCatching { Condition.valueOf(it.trim()) }.getOrNull() }
                ?.toSet() ?: emptySet(),
            languageStyle = prefs[Keys.LANGUAGE]?.let { runCatching { LanguageStyle.valueOf(it) }.getOrNull() }
                ?: LanguageStyle.STANDARD,
            theme = prefs[Keys.THEME]?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() }
                ?: AppTheme.CALM,
            appLockEnabled = prefs[Keys.APP_LOCK] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ON] ?: true,
            reminderTime = prefs[Keys.REMINDER_TIME] ?: "08:00",
            syncEnabled = prefs[Keys.SYNC_ON] ?: false,
            lastSyncedAt = prefs[Keys.LAST_SYNCED] ?: 0L,
            discreetNotifications = prefs[Keys.DISCREET] ?: false,
            lifeState = prefs[Keys.LIFE_STATE]?.let { runCatching { LifeState.valueOf(it) }.getOrNull() }
                ?: LifeState.CYCLING,
            birthControlMode = prefs[Keys.BC_MODE] ?: false,
            pillReminderEnabled = prefs[Keys.PILL_ON] ?: false,
            pillReminderTime = prefs[Keys.PILL_TIME] ?: "21:00",
            teenMode = prefs[Keys.TEEN_MODE] ?: false,
            ovulationReminderEnabled = prefs[Keys.OVULATION_ON] ?: false,
            waterReminderEnabled = prefs[Keys.WATER_ON] ?: false,
            doctorAppointmentAt = prefs[Keys.DOCTOR_AT] ?: 0L,
            doctorAppointmentLabel = prefs[Keys.DOCTOR_LABEL] ?: "",
            pregnancyTimeline = prefs[Keys.PREGNANCY_TIMELINE]
                ?.let { runCatching { PregnancyTimeline.valueOf(it) }.getOrNull() },
            tryingDuration = prefs[Keys.TRYING_DURATION]
                ?.let { runCatching { TryingDuration.valueOf(it) }.getOrNull() },
            cycleRegularity = prefs[Keys.CYCLE_REGULARITY]
                ?.let { runCatching { CycleRegularity.valueOf(it) }.getOrNull() },
            fertilityConfidence = prefs[Keys.FERTILITY_CONFIDENCE]
                ?.let { runCatching { FertilityConfidence.valueOf(it) }.getOrNull() },
            birthControlType = prefs[Keys.BIRTH_CONTROL_TYPE]
                ?.let { runCatching { BirthControlType.valueOf(it) }.getOrNull() },
            partnerSupport = prefs[Keys.PARTNER_SUPPORT]
                ?.let { runCatching { PartnerSupport.valueOf(it) }.getOrNull() },
            onboardingSymptoms = prefs[Keys.ONBOARDING_SYMPTOMS]
                ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
            lifestyleFactors = prefs[Keys.LIFESTYLE_FACTORS]
                ?.split(",")
                ?.mapNotNull { runCatching { LifestyleFactor.valueOf(it.trim()) }.getOrNull() }
                ?.toSet() ?: emptySet(),
            personalizationPriorities = prefs[Keys.PERSONALIZATION_PRIORITIES]
                ?.split(",")
                ?.mapNotNull { runCatching { PersonalizationPriority.valueOf(it.trim()) }.getOrNull() }
                ?.toSet() ?: emptySet(),
            supportPreferences = prefs[Keys.SUPPORT_PREFERENCES]
                ?.split(",")
                ?.mapNotNull { runCatching { SupportPreference.valueOf(it.trim()) }.getOrNull() }
                ?.toSet() ?: emptySet(),
            dashboardWelcomeDismissed = prefs[Keys.DASHBOARD_WELCOME_DISMISSED] ?: false
        )
    }

    suspend fun setOnboardingDone() = ds.edit { it[Keys.ONBOARDING_DONE] = true }
    suspend fun setGoal(goal: UserGoal) = ds.edit { it[Keys.GOAL] = goal.name }
    suspend fun setConditions(conditions: Set<Condition>) =
        ds.edit { it[Keys.CONDITIONS] = conditions.joinToString(",") { c -> c.name } }
    suspend fun setLanguageStyle(style: LanguageStyle) = ds.edit { it[Keys.LANGUAGE] = style.name }
    suspend fun setTheme(theme: AppTheme) = ds.edit { it[Keys.THEME] = theme.name }
    suspend fun setAppLock(enabled: Boolean) = ds.edit { it[Keys.APP_LOCK] = enabled }
    suspend fun setReminder(enabled: Boolean, time: String) =
        ds.edit { it[Keys.REMINDER_ON] = enabled; it[Keys.REMINDER_TIME] = time }
    suspend fun setSyncEnabled(enabled: Boolean) = ds.edit { it[Keys.SYNC_ON] = enabled }
    suspend fun setLastSynced(epochMillis: Long) = ds.edit { it[Keys.LAST_SYNCED] = epochMillis }
    suspend fun setDiscreetNotifications(enabled: Boolean) = ds.edit { it[Keys.DISCREET] = enabled }
    suspend fun setLifeState(state: LifeState) = ds.edit { it[Keys.LIFE_STATE] = state.name }
    suspend fun setBirthControlMode(enabled: Boolean) = ds.edit { it[Keys.BC_MODE] = enabled }
    suspend fun setPillReminder(enabled: Boolean, time: String) =
        ds.edit { it[Keys.PILL_ON] = enabled; it[Keys.PILL_TIME] = time }
    suspend fun setTeenMode(enabled: Boolean) = ds.edit { it[Keys.TEEN_MODE] = enabled }
    suspend fun setOvulationReminder(enabled: Boolean) = ds.edit { it[Keys.OVULATION_ON] = enabled }
    suspend fun setWaterReminder(enabled: Boolean) = ds.edit { it[Keys.WATER_ON] = enabled }
    suspend fun setDoctorAppointment(epochMillis: Long, label: String) =
        ds.edit { it[Keys.DOCTOR_AT] = epochMillis; it[Keys.DOCTOR_LABEL] = label }

    suspend fun saveOnboardingAnswers(
        pregnancyTimeline: PregnancyTimeline? = null,
        tryingDuration: TryingDuration? = null,
        cycleRegularity: CycleRegularity? = null,
        fertilityConfidence: FertilityConfidence? = null,
        birthControlType: BirthControlType? = null,
        partnerSupport: PartnerSupport? = null,
        onboardingSymptoms: Set<String> = emptySet(),
        lifestyleFactors: Set<LifestyleFactor> = emptySet(),
        personalizationPriorities: Set<PersonalizationPriority> = emptySet(),
        supportPreferences: Set<SupportPreference> = emptySet()
    ) = ds.edit { prefs ->
        pregnancyTimeline?.let { prefs[Keys.PREGNANCY_TIMELINE] = it.name }
        tryingDuration?.let { prefs[Keys.TRYING_DURATION] = it.name }
        cycleRegularity?.let { prefs[Keys.CYCLE_REGULARITY] = it.name }
        fertilityConfidence?.let { prefs[Keys.FERTILITY_CONFIDENCE] = it.name }
        birthControlType?.let { prefs[Keys.BIRTH_CONTROL_TYPE] = it.name }
        partnerSupport?.let { prefs[Keys.PARTNER_SUPPORT] = it.name }
        prefs[Keys.ONBOARDING_SYMPTOMS] = onboardingSymptoms.joinToString(",")
        prefs[Keys.LIFESTYLE_FACTORS] = lifestyleFactors.joinToString(",") { it.name }
        prefs[Keys.PERSONALIZATION_PRIORITIES] = personalizationPriorities.joinToString(",") { it.name }
        prefs[Keys.SUPPORT_PREFERENCES] = supportPreferences.joinToString(",") { it.name }
    }

    suspend fun setDashboardWelcomeDismissed() = ds.edit { it[Keys.DASHBOARD_WELCOME_DISMISSED] = true }

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GOAL = stringPreferencesKey("goal")
        val CONDITIONS = stringPreferencesKey("conditions")
        val LANGUAGE = stringPreferencesKey("language_style")
        val THEME = stringPreferencesKey("theme")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val REMINDER_ON = booleanPreferencesKey("reminder_on")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
        val SYNC_ON = booleanPreferencesKey("sync_on")
        val LAST_SYNCED = longPreferencesKey("last_synced")
        val DISCREET = booleanPreferencesKey("discreet_notifications")
        val LIFE_STATE = stringPreferencesKey("life_state")
        val BC_MODE = booleanPreferencesKey("birth_control_mode")
        val PILL_ON = booleanPreferencesKey("pill_reminder_on")
        val PILL_TIME = stringPreferencesKey("pill_reminder_time")
        val TEEN_MODE = booleanPreferencesKey("teen_mode")
        val OVULATION_ON = booleanPreferencesKey("ovulation_reminder_on")
        val WATER_ON = booleanPreferencesKey("water_reminder_on")
        val DOCTOR_AT = longPreferencesKey("doctor_appointment_at")
        val DOCTOR_LABEL = stringPreferencesKey("doctor_appointment_label")
        val PREGNANCY_TIMELINE = stringPreferencesKey("pregnancy_timeline")
        val TRYING_DURATION = stringPreferencesKey("trying_duration")
        val CYCLE_REGULARITY = stringPreferencesKey("cycle_regularity")
        val FERTILITY_CONFIDENCE = stringPreferencesKey("fertility_confidence")
        val BIRTH_CONTROL_TYPE = stringPreferencesKey("birth_control_type")
        val PARTNER_SUPPORT = stringPreferencesKey("partner_support")
        val ONBOARDING_SYMPTOMS = stringPreferencesKey("onboarding_symptoms")
        val LIFESTYLE_FACTORS = stringPreferencesKey("lifestyle_factors")
        val PERSONALIZATION_PRIORITIES = stringPreferencesKey("personalization_priorities")
        val SUPPORT_PREFERENCES = stringPreferencesKey("support_preferences")
        val DASHBOARD_WELCOME_DISMISSED = booleanPreferencesKey("dashboard_welcome_dismissed")
    }
}
