package com.ora.health.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ora.health.data.repository.CycleRepository
import com.ora.health.data.repository.UserPreferencesRepository
import com.ora.health.domain.model.BirthControlType
import com.ora.health.domain.model.Condition
import com.ora.health.domain.model.CycleRegularity
import com.ora.health.domain.model.FertilityConfidence
import com.ora.health.domain.model.LifeState
import com.ora.health.domain.model.LifestyleFactor
import com.ora.health.domain.model.PartnerSupport
import com.ora.health.domain.model.PersonalizationPriority
import com.ora.health.domain.model.PregnancyTimeline
import com.ora.health.domain.model.SupportPreference
import com.ora.health.domain.model.TryingDuration
import com.ora.health.domain.model.UserGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * "Ora TTC Onboarding V1" screen order. Most steps apply to every goal; a few are
 * shown only when relevant (see [computeSteps]) so the shell stays one flow for everyone.
 */
enum class OnboardingStep {
    WELCOME,
    GOAL,
    TRANSITION_1,
    EMOTIONAL_CONNECTION,
    CONDITION_SELECT,
    TIMELINE,
    TRYING_DURATION,
    CYCLE_REGULARITY,
    FERTILITY_CONFIDENCE,
    EDUCATION_CARD,
    BIRTH_CONTROL,
    PARTNER_SUPPORT,
    CYCLE_BASICS,
    SYMPTOMS,
    LIFESTYLE,
    TRUST,
    PERSONALIZATION_PRIORITIES,
    ANALYSIS,
    SUPPORT_PREFERENCE,
    PERSONALIZED_OUTCOME,
    ACCOUNT_CREATION
}

/**
 * TTC-only steps (timeline, experience, fertility awareness, education, birth control,
 * partner support) are skipped for every other goal; the condition picker only shows
 * for [UserGoal.REPRODUCTIVE_HEALTH] so the existing 5-condition-modes feature still
 * gets fed during onboarding.
 */
private fun computeSteps(goal: UserGoal?): List<OnboardingStep> = buildList {
    add(OnboardingStep.WELCOME)
    add(OnboardingStep.GOAL)
    add(OnboardingStep.TRANSITION_1)
    add(OnboardingStep.EMOTIONAL_CONNECTION)
    if (goal == UserGoal.REPRODUCTIVE_HEALTH) add(OnboardingStep.CONDITION_SELECT)
    if (goal == UserGoal.TTC) {
        add(OnboardingStep.TIMELINE)
        add(OnboardingStep.TRYING_DURATION)
    }
    add(OnboardingStep.CYCLE_REGULARITY)
    if (goal == UserGoal.TTC) {
        add(OnboardingStep.FERTILITY_CONFIDENCE)
        add(OnboardingStep.EDUCATION_CARD)
        add(OnboardingStep.BIRTH_CONTROL)
        add(OnboardingStep.PARTNER_SUPPORT)
    }
    add(OnboardingStep.CYCLE_BASICS)
    add(OnboardingStep.SYMPTOMS)
    add(OnboardingStep.LIFESTYLE)
    add(OnboardingStep.TRUST)
    add(OnboardingStep.PERSONALIZATION_PRIORITIES)
    add(OnboardingStep.ANALYSIS)
    add(OnboardingStep.SUPPORT_PREFERENCE)
    add(OnboardingStep.PERSONALIZED_OUTCOME)
    add(OnboardingStep.ACCOUNT_CREATION)
}

data class OnboardingUiState(
    val stepIndex: Int = 0,
    val steps: List<OnboardingStep> = computeSteps(null),
    val goal: UserGoal? = null,
    val conditions: Set<Condition> = emptySet(),
    val pregnancyTimeline: PregnancyTimeline? = null,
    val tryingDuration: TryingDuration? = null,
    val cycleRegularity: CycleRegularity? = null,
    val fertilityConfidence: FertilityConfidence? = null,
    val birthControlType: BirthControlType? = null,
    val partnerSupport: PartnerSupport? = null,
    val lastPeriodDate: LocalDate? = null,
    val typicalCycleLength: Int = 28,
    val symptoms: Set<String> = emptySet(),
    val lifestyleFactors: Set<LifestyleFactor> = emptySet(),
    val personalizationPriorities: Set<PersonalizationPriority> = emptySet(),
    val supportPreferences: Set<SupportPreference> = emptySet(),
    val isComplete: Boolean = false
) {
    val currentStep: OnboardingStep get() = steps[stepIndex]
    val canGoBack: Boolean get() = stepIndex > 0
    val isLastStep: Boolean get() = stepIndex == steps.lastIndex
}

private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: UserPreferencesRepository,
    private val cycleRepo: CycleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun next() = _state.update { s ->
        s.copy(stepIndex = (s.stepIndex + 1).coerceAtMost(s.steps.lastIndex))
    }

    fun back() = _state.update { s -> s.copy(stepIndex = (s.stepIndex - 1).coerceAtLeast(0)) }

    /** Re-derives the step list for the chosen goal; earlier steps never change so this is safe mid-flow. */
    fun selectGoal(goal: UserGoal) = _state.update { it.copy(goal = goal, steps = computeSteps(goal)) }

    fun toggleCondition(condition: Condition) =
        _state.update { it.copy(conditions = it.conditions.toggled(condition)) }

    fun setPregnancyTimeline(v: PregnancyTimeline) = _state.update { it.copy(pregnancyTimeline = v) }
    fun setTryingDuration(v: TryingDuration) = _state.update { it.copy(tryingDuration = v) }
    fun setCycleRegularity(v: CycleRegularity) = _state.update { it.copy(cycleRegularity = v) }
    fun setFertilityConfidence(v: FertilityConfidence) = _state.update { it.copy(fertilityConfidence = v) }
    fun setBirthControlType(v: BirthControlType) = _state.update { it.copy(birthControlType = v) }
    fun setPartnerSupport(v: PartnerSupport) = _state.update { it.copy(partnerSupport = v) }
    fun setLastPeriodDate(date: LocalDate?) = _state.update { it.copy(lastPeriodDate = date) }
    fun setTypicalCycleLength(days: Int) = _state.update { it.copy(typicalCycleLength = days) }
    fun toggleSymptom(symptom: String) = _state.update { it.copy(symptoms = it.symptoms.toggled(symptom)) }
    fun toggleLifestyleFactor(factor: LifestyleFactor) =
        _state.update { it.copy(lifestyleFactors = it.lifestyleFactors.toggled(factor)) }
    fun togglePersonalizationPriority(p: PersonalizationPriority) =
        _state.update { it.copy(personalizationPriorities = it.personalizationPriorities.toggled(p)) }
    fun toggleSupportPreference(p: SupportPreference) =
        _state.update { it.copy(supportPreferences = it.supportPreferences.toggled(p)) }

    /** Persists every answer collected across the flow, seeds a first cycle entry, and marks onboarding done. */
    fun completeOnboarding() {
        val s = _state.value
        viewModelScope.launch {
            val goal = s.goal ?: UserGoal.UNDERSTAND_BODY
            prefs.setGoal(goal)
            prefs.setConditions(s.conditions)
            prefs.saveOnboardingAnswers(
                pregnancyTimeline = s.pregnancyTimeline,
                tryingDuration = s.tryingDuration,
                cycleRegularity = s.cycleRegularity,
                fertilityConfidence = s.fertilityConfidence,
                birthControlType = s.birthControlType,
                partnerSupport = s.partnerSupport,
                onboardingSymptoms = s.symptoms,
                lifestyleFactors = s.lifestyleFactors,
                personalizationPriorities = s.personalizationPriorities,
                supportPreferences = s.supportPreferences
            )
            if (goal == UserGoal.PREGNANCY_TRACKING) {
                prefs.setLifeState(LifeState.PREGNANT)
            }
            val bc = s.birthControlType
            if (bc != null && bc != BirthControlType.NONE && bc != BirthControlType.PREFER_NOT_TO_SAY) {
                prefs.setBirthControlMode(true)
            }
            val lastPeriodDate = s.lastPeriodDate
            if (lastPeriodDate != null) {
                cycleRepo.startPeriod(lastPeriodDate)
                val length = s.typicalCycleLength
                if (length in 15..60) {
                    val priorStart = lastPeriodDate.minusDays(length.toLong())
                    cycleRepo.startPeriod(priorStart)
                    cycleRepo.endPeriod(lastPeriodDate.minusDays(1))
                }
            }
            prefs.setOnboardingDone()
            _state.update { it.copy(isComplete = true) }
        }
    }
}
